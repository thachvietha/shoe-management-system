/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package shoesvip.entity;

/**
 *
 * @author Gigabyte
 */
public class diachiphieunguoinhan {

    private int iddiachiphieunguoinhan;
    private String tenguoinhan;
    private String diachichitietnguoinhan;
    private String sodienthoainguoinhan;
    private String phuongnguoinhan;
    private String huyennguoinhan;
    private String tinhnguoinhan;
    private String ghichunguoinhan;
    private boolean trangthaian;
    private String madcpnn;

    public diachiphieunguoinhan(int iddiachiphieunguoinhan, String tenguoinhan, String diachichitietnguoinhan, String sodienthoainguoinhan, String phuongnguoinhan, String huyennguoinhan, String tinhnguoinhan, String ghichunguoinhan, boolean trangthaian, String madcpnn) {
        this.iddiachiphieunguoinhan = iddiachiphieunguoinhan;
        this.tenguoinhan = tenguoinhan;
        this.diachichitietnguoinhan = diachichitietnguoinhan;
        this.sodienthoainguoinhan = sodienthoainguoinhan;
        this.phuongnguoinhan = phuongnguoinhan;
        this.huyennguoinhan = huyennguoinhan;
        this.tinhnguoinhan = tinhnguoinhan;
        this.ghichunguoinhan = ghichunguoinhan;
        this.trangthaian = trangthaian;
        this.madcpnn = madcpnn;
    }

    public diachiphieunguoinhan() {
    }

    public diachiphieunguoinhan(String tenguoinhan, String diachichitietnguoinhan, String sodienthoainguoinhan, String phuongnguoinhan, String huyennguoinhan, String tinhnguoinhan, String ghichunguoinhan, boolean trangthaian, String madcpnn) {
        this.tenguoinhan = tenguoinhan;
        this.diachichitietnguoinhan = diachichitietnguoinhan;
        this.sodienthoainguoinhan = sodienthoainguoinhan;
        this.phuongnguoinhan = phuongnguoinhan;
        this.huyennguoinhan = huyennguoinhan;
        this.tinhnguoinhan = tinhnguoinhan;
        this.ghichunguoinhan = ghichunguoinhan;
        this.trangthaian = trangthaian;
        this.madcpnn = madcpnn;
    }

    public int getIddiachiphieunguoinhan() {
        return iddiachiphieunguoinhan;
    }

    public void setIddiachiphieunguoinhan(int iddiachiphieunguoinhan) {
        this.iddiachiphieunguoinhan = iddiachiphieunguoinhan;
    }

    public String getTenguoinhan() {
        return tenguoinhan;
    }

    public void setTenguoinhan(String tenguoinhan) {
        this.tenguoinhan = tenguoinhan;
    }

    public String getDiachichitietnguoinhan() {
        return diachichitietnguoinhan;
    }

    public void setDiachichitietnguoinhan(String diachichitietnguoinhan) {
        this.diachichitietnguoinhan = diachichitietnguoinhan;
    }

    public String getSodienthoainguoinhan() {
        return sodienthoainguoinhan;
    }

    public void setSodienthoainguoinhan(String sodienthoainguoinhan) {
        this.sodienthoainguoinhan = sodienthoainguoinhan;
    }

    public String getPhuongnguoinhan() {
        return phuongnguoinhan;
    }

    public void setPhuongnguoinhan(String phuongnguoinhan) {
        this.phuongnguoinhan = phuongnguoinhan;
    }

    public String getHuyennguoinhan() {
        return huyennguoinhan;
    }

    public void setHuyennguoinhan(String huyennguoinhan) {
        this.huyennguoinhan = huyennguoinhan;
    }

    public String getTinhnguoinhan() {
        return tinhnguoinhan;
    }

    public void setTinhnguoinhan(String tinhnguoinhan) {
        this.tinhnguoinhan = tinhnguoinhan;
    }

    public String getGhichunguoinhan() {
        return ghichunguoinhan;
    }

    public void setGhichunguoinhan(String ghichunguoinhan) {
        this.ghichunguoinhan = ghichunguoinhan;
    }

    public boolean isTrangthaian() {
        return trangthaian;
    }

    public void setTrangthaian(boolean trangthaian) {
        this.trangthaian = trangthaian;
    }

    public String getMadcpnn() {
        return madcpnn;
    }

    public void setMadcpnn(String madcpnn) {
        this.madcpnn = madcpnn;
    }

    
}
