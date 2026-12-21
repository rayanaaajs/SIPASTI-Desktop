-- SIPASTI DESKTOP | PostgreSQL 12+ | skema baru, tanpa data dummy
-- 1. Di koneksi postgres, jalankan terpisah: CREATE DATABASE sipasti_desktop;
-- 2. Pindah koneksi DBeaver ke database sipasti_desktop.
-- 3. Jalankan SELURUH file sebagai SQL Script (bukan satu statement).
-- Tidak ada DROP, penghapusan data, atau perubahan database web.
-- Jalankan sekali pada database kosong. Jika gagal, ROLLBACK sebelum mencoba lagi.

BEGIN;
DO $$
BEGIN
    IF current_database() <> 'sipasti_desktop' THEN
        RAISE EXCEPTION 'Pilih database sipasti_desktop terlebih dahulu.';
    END IF;
END;
$$;

CREATE TABLE public.admin (
    id_admin integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nama_admin varchar(100) NOT NULL CHECK (btrim(nama_admin) <> ''),
    username varchar(50) NOT NULL CHECK (btrim(username) <> ''),
    password_hash varchar(255) NOT NULL CHECK (btrim(password_hash) <> '')
);
CREATE UNIQUE INDEX uq_admin_username ON public.admin (lower(btrim(username)));

CREATE TABLE public.teknisi (
    id_teknisi integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nama_teknisi varchar(100) NOT NULL CHECK (btrim(nama_teknisi) <> ''),
    no_telepon varchar(20),
    status varchar(10) NOT NULL DEFAULT 'Aktif'
        CHECK (status IN ('Aktif', 'Nonaktif'))
);

CREATE TABLE public.pelanggan (
    id_pelanggan integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nama_pelanggan varchar(100) NOT NULL CHECK (btrim(nama_pelanggan) <> ''),
    no_telepon varchar(20) NOT NULL CHECK (btrim(no_telepon) <> ''),
    alamat varchar(255)
);

CREATE TABLE public.tipe_sparepart (
    id_tipe integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nama_tipe varchar(100) NOT NULL CHECK (btrim(nama_tipe) <> '')
);
CREATE UNIQUE INDEX uq_tipe_nama ON public.tipe_sparepart (lower(btrim(nama_tipe)));

CREATE TABLE public.sparepart (
    id_sparepart integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_tipe integer NOT NULL REFERENCES public.tipe_sparepart(id_tipe),
    nama_sparepart varchar(150) NOT NULL CHECK (btrim(nama_sparepart) <> ''),
    stok_tersedia integer NOT NULL DEFAULT 0 CHECK (stok_tersedia >= 0),
    harga_satuan numeric(14,2) NOT NULL CHECK (harga_satuan >= 0)
);

CREATE SEQUENCE public.no_nota_seq MINVALUE 1 MAXVALUE 9999999 NO CYCLE;

CREATE TABLE public.servis (
    no_nota varchar(10) PRIMARY KEY DEFAULT
        ('SC-' || lpad(nextval('public.no_nota_seq')::text, 7, '0')),
    id_pelanggan integer NOT NULL REFERENCES public.pelanggan(id_pelanggan),
    id_teknisi integer NOT NULL REFERENCES public.teknisi(id_teknisi),
    id_admin integer NOT NULL REFERENCES public.admin(id_admin),
    tanggal_masuk timestamptz NOT NULL DEFAULT now(),
    tanggal_selesai timestamptz,
    tanggal_dibatalkan timestamptz,
    jenis_perangkat varchar(50) NOT NULL CHECK (btrim(jenis_perangkat) <> ''),
    merek_model varchar(120) NOT NULL CHECK (btrim(merek_model) <> ''),
    keluhan text NOT NULL CHECK (btrim(keluhan) <> ''),
    catatan text,
    jenis_layanan varchar(10) NOT NULL DEFAULT 'Reguler'
        CHECK (jenis_layanan IN ('Reguler', 'Express')),
    status_pengerjaan varchar(15) NOT NULL DEFAULT 'Menunggu'
        CHECK (status_pengerjaan IN ('Menunggu', 'Selesai', 'Dibatalkan')),
    biaya_jasa numeric(14,2) CHECK (biaya_jasa >= 0),
    biaya_express numeric(14,2) NOT NULL DEFAULT 0 CHECK (biaya_express >= 0),
    CHECK (jenis_layanan = 'Express' OR biaya_express = 0),
    CHECK (status_pengerjaan = 'Selesai' OR
        (biaya_jasa IS NULL AND biaya_express = 0)),
    CHECK (
        (status_pengerjaan = 'Menunggu' AND tanggal_selesai IS NULL AND tanggal_dibatalkan IS NULL)
        OR (status_pengerjaan = 'Selesai' AND tanggal_selesai IS NOT NULL AND tanggal_dibatalkan IS NULL)
        OR (status_pengerjaan = 'Dibatalkan' AND tanggal_selesai IS NULL AND tanggal_dibatalkan IS NOT NULL)
    )
);

CREATE TABLE public.detail_servis (
    id_detail integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    no_nota varchar(10) NOT NULL REFERENCES public.servis(no_nota),
    id_sparepart integer NOT NULL REFERENCES public.sparepart(id_sparepart),
    jumlah_dipakai integer NOT NULL CHECK (jumlah_dipakai >= 0),
    harga_satuan numeric(14,2) NOT NULL CHECK (harga_satuan >= 0),
    subtotal_harga numeric(24,2) GENERATED ALWAYS AS
        (jumlah_dipakai * harga_satuan) STORED,
    UNIQUE (no_nota, id_sparepart)
);

CREATE TABLE public.validasi (
    no_nota varchar(10) PRIMARY KEY REFERENCES public.servis(no_nota),
    status_pembayaran varchar(20) NOT NULL DEFAULT 'Belum Dibayar'
        CHECK (status_pembayaran IN ('Belum Dibayar', 'Lunas')),
    status_pengambilan varchar(20) NOT NULL DEFAULT 'Belum Diambil'
        CHECK (status_pengambilan IN ('Belum Diambil', 'Sudah Diambil')),
    tanggal_bayar timestamptz,
    tanggal_diambil timestamptz,
    CHECK (status_pengambilan <> 'Sudah Diambil' OR status_pembayaran = 'Lunas'),
    CHECK ((status_pembayaran = 'Lunas') = (tanggal_bayar IS NOT NULL)),
    CHECK ((status_pengambilan = 'Sudah Diambil') = (tanggal_diambil IS NOT NULL))
);

CREATE INDEX idx_servis_status ON public.servis(status_pengerjaan, tanggal_masuk);
CREATE INDEX idx_servis_teknisi ON public.servis(id_teknisi, status_pengerjaan);
CREATE INDEX idx_servis_pelanggan ON public.servis(id_pelanggan);
CREATE INDEX idx_sparepart_tipe ON public.sparepart(id_tipe);
CREATE INDEX idx_detail_sparepart ON public.detail_servis(id_sparepart);

-- 1. Teknisi dengan antrean aktif tidak boleh dinonaktifkan.
CREATE OR REPLACE FUNCTION public.fn_validasi_teknisi() RETURNS trigger
LANGUAGE plpgsql AS $$
BEGIN
    IF NEW.status = 'Nonaktif' AND OLD.status = 'Aktif' AND EXISTS (
        SELECT 1 FROM public.servis
        WHERE id_teknisi = OLD.id_teknisi AND status_pengerjaan = 'Menunggu'
    ) THEN
        RAISE EXCEPTION 'Teknisi masih memiliki antrean aktif.';
    END IF;
    RETURN NEW;
END;
$$;
CREATE TRIGGER trg_validasi_teknisi BEFORE UPDATE OF status ON public.teknisi
FOR EACH ROW EXECUTE FUNCTION public.fn_validasi_teknisi();

-- 2. Nota baru selalu Menunggu. Status terminal tidak boleh diubah.
-- Setelah selesai, hanya biaya yang boleh diedit selama belum lunas.
CREATE OR REPLACE FUNCTION public.fn_validasi_servis() RETURNS trigger
LANGUAGE plpgsql AS $$
DECLARE
    v_status_teknisi varchar(10);
BEGIN
    IF TG_OP = 'INSERT' THEN
        IF NEW.status_pengerjaan <> 'Menunggu' THEN
            RAISE EXCEPTION 'Antrean baru harus berstatus Menunggu.';
        END IF;
        NEW.tanggal_selesai := NULL;
        NEW.tanggal_dibatalkan := NULL;
    ELSE
        IF NEW.no_nota IS DISTINCT FROM OLD.no_nota OR
           NEW.id_admin IS DISTINCT FROM OLD.id_admin OR
           NEW.tanggal_masuk IS DISTINCT FROM OLD.tanggal_masuk THEN
            RAISE EXCEPTION 'Identitas nota tidak boleh diubah.';
        END IF;

        IF OLD.status_pengerjaan = 'Dibatalkan' THEN
            RAISE EXCEPTION 'Servis dibatalkan sudah menjadi riwayat.';
        END IF;

        IF OLD.status_pengerjaan = 'Selesai' THEN
            IF EXISTS (SELECT 1 FROM public.validasi
                WHERE no_nota = OLD.no_nota AND status_pembayaran = 'Lunas') THEN
                RAISE EXCEPTION 'Rincian servis yang sudah lunas tidak boleh diubah.';
            END IF;
            IF ROW(NEW.id_teknisi, NEW.id_pelanggan, NEW.status_pengerjaan,
                   NEW.jenis_perangkat, NEW.merek_model, NEW.keluhan, NEW.catatan,
                   NEW.jenis_layanan, NEW.tanggal_selesai, NEW.tanggal_dibatalkan)
                IS DISTINCT FROM
               ROW(OLD.id_teknisi, OLD.id_pelanggan, OLD.status_pengerjaan,
                   OLD.jenis_perangkat, OLD.merek_model, OLD.keluhan, OLD.catatan,
                   OLD.jenis_layanan, OLD.tanggal_selesai, OLD.tanggal_dibatalkan) THEN
                RAISE EXCEPTION 'Servis selesai hanya boleh diubah rincian biayanya sebelum lunas.';
            END IF;
            RETURN NEW;
        END IF;

        NEW.tanggal_selesai := CASE WHEN NEW.status_pengerjaan = 'Selesai' THEN clock_timestamp() ELSE NULL END;
        NEW.tanggal_dibatalkan := CASE WHEN NEW.status_pengerjaan = 'Dibatalkan' THEN clock_timestamp() ELSE NULL END;
    END IF;

    -- Lock data teknisi untuk menghindari penugasan bersamaan dengan penonaktifan.
    SELECT status INTO v_status_teknisi FROM public.teknisi
    WHERE id_teknisi = NEW.id_teknisi FOR UPDATE;
    IF NOT FOUND OR v_status_teknisi <> 'Aktif' THEN
        RAISE EXCEPTION 'Pilih teknisi yang aktif.';
    END IF;
    RETURN NEW;
END;
$$;
CREATE TRIGGER trg_validasi_servis BEFORE INSERT OR UPDATE ON public.servis
FOR EACH ROW EXECUTE FUNCTION public.fn_validasi_servis();

-- 3. Validasi dibuat otomatis setelah nota menjadi Selesai.
CREATE OR REPLACE FUNCTION public.fn_buat_validasi() RETURNS trigger
LANGUAGE plpgsql AS $$
BEGIN
    IF OLD.status_pengerjaan = 'Menunggu' AND NEW.status_pengerjaan = 'Selesai' THEN
        INSERT INTO public.validasi(no_nota) VALUES (NEW.no_nota);
    END IF;
    RETURN NEW;
END;
$$;
CREATE TRIGGER trg_buat_validasi AFTER UPDATE OF status_pengerjaan ON public.servis
FOR EACH ROW EXECUTE FUNCTION public.fn_buat_validasi();

-- 4. Pemakaian sparepart saat finalisasi, sebelum pembayaran.
-- Harga transaksi diambil dari harga master pada INSERT, lalu tidak berubah.
-- Koreksi kuantitas sebelum lunas hanya mengubah SELISIH stok.
-- Kuantitas 0 pada UPDATE membatalkan pemakaian tanpa menghapus riwayat baris.
CREATE OR REPLACE FUNCTION public.fn_stok_pemakaian() RETURNS trigger
LANGUAGE plpgsql AS $$
DECLARE
    v_status varchar(15);
    v_selisih integer;
    v_harga numeric(14,2);
    v_stok integer;
BEGIN
    IF NEW.jumlah_dipakai IS NULL OR NEW.jumlah_dipakai < 0 THEN
        RAISE EXCEPTION 'Jumlah sparepart tidak valid.';
    END IF;
    IF TG_OP = 'UPDATE' THEN
        IF ROW(NEW.id_detail, NEW.no_nota, NEW.id_sparepart, NEW.harga_satuan)
            IS DISTINCT FROM ROW(OLD.id_detail, OLD.no_nota, OLD.id_sparepart, OLD.harga_satuan) THEN
            RAISE EXCEPTION 'Identitas dan harga transaksi sparepart tidak boleh diubah.';
        END IF;
        v_selisih := NEW.jumlah_dipakai - OLD.jumlah_dipakai;
    ELSE
        IF NEW.jumlah_dipakai <= 0 THEN
            RAISE EXCEPTION 'Pemakaian baru minimal satu unit.';
        END IF;
        v_selisih := NEW.jumlah_dipakai;
    END IF;

    SELECT status_pengerjaan INTO v_status FROM public.servis
    WHERE no_nota = NEW.no_nota FOR UPDATE;
    IF NOT FOUND OR v_status <> 'Selesai' THEN
        RAISE EXCEPTION 'Sparepart hanya dapat dicatat saat finalisasi servis selesai.';
    END IF;
    IF EXISTS (SELECT 1 FROM public.validasi
        WHERE no_nota = NEW.no_nota AND status_pembayaran = 'Lunas') THEN
        RAISE EXCEPTION 'Pemakaian sparepart tidak dapat diubah setelah lunas.';
    END IF;

    SELECT stok_tersedia, harga_satuan INTO v_stok, v_harga
    FROM public.sparepart WHERE id_sparepart = NEW.id_sparepart FOR UPDATE;
    IF NOT FOUND OR v_stok < v_selisih THEN
        RAISE EXCEPTION 'Sparepart tidak ditemukan atau stok tidak mencukupi.';
    END IF;
    IF TG_OP = 'INSERT' THEN
        NEW.harga_satuan := v_harga;
    END IF;
    RETURN NEW;
END;
$$;
CREATE TRIGGER trg_stok_pemakaian BEFORE INSERT OR UPDATE ON public.detail_servis
FOR EACH ROW EXECUTE FUNCTION public.fn_stok_pemakaian();

-- Perubahan stok hanya setelah baris benar-benar INSERT/UPDATE.
-- Ini juga menghindari stok berkurang jika INSERT konflik dan baris tidak masuk.
CREATE OR REPLACE FUNCTION public.fn_ubah_stok() RETURNS trigger
LANGUAGE plpgsql AS $$
DECLARE
    v_selisih integer;
BEGIN
    IF TG_OP = 'INSERT' THEN
        v_selisih := NEW.jumlah_dipakai;
    ELSE
        v_selisih := NEW.jumlah_dipakai - OLD.jumlah_dipakai;
    END IF;
    IF v_selisih <> 0 THEN
        UPDATE public.sparepart SET stok_tersedia = stok_tersedia - v_selisih
        WHERE id_sparepart = NEW.id_sparepart AND stok_tersedia >= v_selisih;
        IF NOT FOUND THEN
            RAISE EXCEPTION 'Stok tidak mencukupi.';
        END IF;
    END IF;
    RETURN NEW;
END;
$$;
CREATE TRIGGER trg_ubah_stok AFTER INSERT OR UPDATE ON public.detail_servis
FOR EACH ROW EXECUTE FUNCTION public.fn_ubah_stok();

-- 5. Pembayaran/pengambilan bersifat searah. Jasa harus diisi (0 juga valid).
CREATE OR REPLACE FUNCTION public.fn_validasi_finalisasi() RETURNS trigger
LANGUAGE plpgsql AS $$
DECLARE
    v_status varchar(15);
    v_jasa numeric(14,2);
BEGIN
    IF TG_OP = 'UPDATE' AND NEW.no_nota IS DISTINCT FROM OLD.no_nota THEN
        RAISE EXCEPTION 'Nomor nota tidak boleh diubah.';
    END IF;
    SELECT status_pengerjaan, biaya_jasa INTO v_status, v_jasa
    FROM public.servis WHERE no_nota = NEW.no_nota FOR UPDATE;
    IF NOT FOUND OR v_status <> 'Selesai' THEN
        RAISE EXCEPTION 'Finalisasi hanya berlaku pada servis selesai.';
    END IF;

    IF TG_OP = 'INSERT' THEN
        IF NEW.status_pembayaran <> 'Belum Dibayar' OR NEW.status_pengambilan <> 'Belum Diambil' THEN
            RAISE EXCEPTION 'Validasi awal harus belum dibayar dan belum diambil.';
        END IF;
        NEW.tanggal_bayar := NULL;
        NEW.tanggal_diambil := NULL;
    ELSE
        IF OLD.status_pengambilan = 'Sudah Diambil' THEN
            RAISE EXCEPTION 'Servis sudah masuk riwayat, tidak dapat diubah.';
        END IF;
        IF OLD.status_pembayaran = 'Lunas' AND NEW.status_pembayaran <> 'Lunas' THEN
            RAISE EXCEPTION 'Pembayaran lunas tidak dapat dikembalikan.';
        END IF;
        IF NEW.status_pembayaran = 'Lunas' AND v_jasa IS NULL THEN
            RAISE EXCEPTION 'Isi biaya jasa terlebih dahulu (0 jika gratis).';
        END IF;
        IF NEW.status_pengambilan = 'Sudah Diambil' AND NEW.status_pembayaran <> 'Lunas' THEN
            RAISE EXCEPTION 'Perangkat belum boleh diambil sebelum lunas.';
        END IF;

        NEW.tanggal_bayar := CASE
            WHEN OLD.status_pembayaran = 'Lunas' THEN OLD.tanggal_bayar
            WHEN NEW.status_pembayaran = 'Lunas' THEN clock_timestamp()
            ELSE NULL END;
        NEW.tanggal_diambil := CASE
            WHEN NEW.status_pengambilan = 'Sudah Diambil' THEN clock_timestamp()
            ELSE NULL END;
    END IF;
    RETURN NEW;
END;
$$;
CREATE TRIGGER trg_validasi_finalisasi BEFORE INSERT OR UPDATE ON public.validasi
FOR EACH ROW EXECUTE FUNCTION public.fn_validasi_finalisasi();

-- 6. Larangan penghapusan transaksi dan master data.
-- Berlaku untuk DELETE dan TRUNCATE biasa, bukan untuk DROP oleh pemilik database.
CREATE OR REPLACE FUNCTION public.fn_larang_hapus() RETURNS trigger
LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'Penghapusan data tidak diizinkan pada SIPASTI Desktop.';
END;
$$;
DO $$
DECLARE
    v_tabel text;
BEGIN
    FOREACH v_tabel IN ARRAY ARRAY['admin','teknisi','pelanggan','tipe_sparepart',
        'sparepart','servis','detail_servis','validasi']
    LOOP
        EXECUTE format('CREATE TRIGGER trg_larang_hapus BEFORE DELETE OR TRUNCATE ON public.%I FOR EACH STATEMENT EXECUTE FUNCTION public.fn_larang_hapus()', v_tabel);
    END LOOP;
END;
$$;

-- View: tampilan stok tanpa duplikasi kolom status.
CREATE VIEW public.v_sparepart AS
SELECT s.id_sparepart, s.id_tipe, t.nama_tipe, s.nama_sparepart,
       s.stok_tersedia, s.harga_satuan,
       CASE WHEN s.stok_tersedia = 0 THEN 'Habis' ELSE 'Tersedia' END AS status_stok
FROM public.sparepart s JOIN public.tipe_sparepart t USING (id_tipe);

-- View: satu sumber daftar antrean, finalisasi, riwayat dan dashboard.
CREATE VIEW public.v_servis AS
SELECT s.*, p.nama_pelanggan, p.no_telepon AS telepon_pelanggan,
       t.nama_teknisi, a.nama_admin,
       COALESCE(d.total_sparepart, 0) AS total_sparepart,
       CASE WHEN s.status_pengerjaan = 'Dibatalkan' THEN 0
            WHEN s.biaya_jasa IS NULL THEN NULL
            ELSE s.biaya_jasa + s.biaya_express + COALESCE(d.total_sparepart, 0)
       END AS total_biaya,
       v.status_pembayaran, v.status_pengambilan, v.tanggal_bayar, v.tanggal_diambil,
       CASE WHEN s.status_pengerjaan = 'Menunggu' THEN 'Antrean'
            WHEN s.status_pengerjaan = 'Dibatalkan' THEN 'Riwayat'
            WHEN v.status_pembayaran = 'Lunas' AND v.status_pengambilan = 'Sudah Diambil' THEN 'Riwayat'
            ELSE 'Finalisasi'
       END AS kategori_transaksi
FROM public.servis s
JOIN public.pelanggan p USING (id_pelanggan)
JOIN public.teknisi t USING (id_teknisi)
JOIN public.admin a USING (id_admin)
LEFT JOIN public.validasi v USING (no_nota)
LEFT JOIN (
    SELECT no_nota, SUM(subtotal_harga) AS total_sparepart
    FROM public.detail_servis GROUP BY no_nota
) d USING (no_nota);

CREATE VIEW public.v_beban_teknisi AS
SELECT t.id_teknisi, t.nama_teknisi, t.status,
       COUNT(s.no_nota) FILTER (WHERE s.status_pengerjaan = 'Menunggu') AS unit_aktif
FROM public.teknisi t LEFT JOIN public.servis s USING (id_teknisi)
GROUP BY t.id_teknisi, t.nama_teknisi, t.status;

COMMIT;

-- Catatan integrasi Java:
-- - Buat admin awal melalui Java menggunakan hash password (mis. BCrypt).
--   Tidak ada akun/password default, dan tidak membutuhkan extension pgcrypto.
-- - Gunakan PreparedStatement dan role DB non-superuser untuk aplikasi.
-- - Simpan biaya, detail sparepart dan pembayaran dalam satu transaksi JDBC.
--   Urutan: biaya -> detail -> pembayaran -> pengambilan; rollback jika gagal.
-- - UPDATE detail dengan jumlah baru (0 untuk membatalkan pemakaian sebelum lunas).
--   Gunakan INSERT untuk part baru dan UPDATE untuk koreksi yang sudah ada.
--   Untuk baris yang sama, UPDATE jumlah_dipakai; jangan UPDATE stok secara manual dari DAO pemakaian.
-- - Ambil nominal hasil perhitungan dari v_servis; Java gunakan BigDecimal.
-- - Gunakan zona Asia/Jakarta pada koneksi JDBC atau saat menampilkan timestamptz.
-- - Status Dibatalkan diasumsikan tanpa tagihan, langsung Riwayat.
-- - View v_servis menampilkan nama master terkini, bukan snapshot nama saat transaksi.
-- - Jangan jalankan DDL/DML sebagai akun superuser aplikasi.
