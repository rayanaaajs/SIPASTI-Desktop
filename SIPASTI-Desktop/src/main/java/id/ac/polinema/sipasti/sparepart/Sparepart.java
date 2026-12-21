/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package id.ac.polinema.sipasti.sparepart;

import java.math.BigDecimal;
/**
 *
 * @author raffa
 */
public class Sparepart {
    
    private int idSparepart;
    private int idTipe;
    private String namaSparepart;
    private int stokTersedia;
    private BigDecimal hargaSatuan;
    
    public Sparepart(){
    }
    public Sparepart(int idSparepart, int idTipe, String namaSparepart, int stokTersedia, BigDecimal hargaSatuan){
        this.idSparepart = idSparepart;
        this.idTipe = idTipe;
        this.namaSparepart = namaSparepart;
        this.stokTersedia = stokTersedia;
        this.hargaSatuan = hargaSatuan;
    }
    public Sparepart(int idTipe, String namaSparepart,int stokTersedia, BigDecimal hargaSatuan) {
        this.idTipe = idTipe;
        this.namaSparepart = namaSparepart;
        this.stokTersedia = stokTersedia;
        this.hargaSatuan = hargaSatuan;
    }
    public int getIdSparepart(){
        return idSparepart;
    }
    public void setIdSparepart(int idSparepart){
        this.idSparepart = idSparepart;
    }
    public int getIdTipe(){
        return idTipe;
    }
    public void setIdTipe(int idTipe){
        this.idTipe = idTipe;
    }
    public String getNamaSparepart(){
        return namaSparepart;
    }
    public void setNamaSparepart(String namaSparepart){
        this.namaSparepart = namaSparepart;
    }
    public int getStokTersedia(){
        return stokTersedia;
    }
    public void setStokTersedia(int stokTersedia){
        this.stokTersedia = stokTersedia;
    }
    public BigDecimal getHargaSatuan(){
        return hargaSatuan;
    }
    public void setHargaSatuan(BigDecimal hargaSatuan){
        this.hargaSatuan = hargaSatuan;
    }
    @Override
    public String toString(){
        return namaSparepart;
    }
}
