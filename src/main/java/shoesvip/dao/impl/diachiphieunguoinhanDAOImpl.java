/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package shoesvip.dao.impl;

import java.util.List;
import shoesvip.dao.diachiphieunguoinhanDAO;
import shoesvip.entity.diachiphieunguoinhan;
import shoesvip.util.XJdbc;
import shoesvip.util.XQuery;

/**
 *
 * @author Gigabyte
 */
public class diachiphieunguoinhanDAOImpl implements diachiphieunguoinhanDAO {

    String cre = "insert into dia_chi_phieu_nguoi_nhan(tenguoinhan,diachichitietnguoinhan,sodienthoainguoinhan,phuongnguoinhan,huyennguoinhan,tinhnguoinhan,ghichunguoinhan,trangthaian,madcpnn)\n"
            + "values (?,?,?,?,?,?,?,?,?)";
    String update = "update dia_chi_phieu_nguoi_nhan set tenguoinhan=?,diachichitietnguoinhan=?,sodienthoainguoinhan=?,phuongnguoinhan=?,huyennguoinhan=?,tinhnguoinhan=?,ghichunguoinhan=?,trangthaian=?,madcpnn=? where iddiachiphieunguoinhan=?";
    String dele = "update dia_chi_phieu_nguoi_nhan set trangthaian=0 where iddiachiphieunguoinhan=?";
    String findall = "select * from dia_chi_phieu_nguoi_nhan \n"
            + "where  trangthaian=1 order by iddiachiphieunguoinhan desc";
    String findbyid = "select * from dia_chi_phieu_nguoi_nhan\n"
            + "where  trangthaian=1 and iddiachiphieunguoinhan=? ";
String findbymadcpnn="select * from dia_chi_phieu_nguoi_nhan where madcpnn=? and trangthaian=1";
    @Override
    public diachiphieunguoinhan create(diachiphieunguoinhan entity) {
        //   throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
        Object[] values = {
            entity.getTenguoinhan(),
            entity.getDiachichitietnguoinhan(),
            entity.getSodienthoainguoinhan(),
            entity.getPhuongnguoinhan(),
            entity.getHuyennguoinhan(),
            entity.getTinhnguoinhan(),
            entity.getGhichunguoinhan(),
            entity.isTrangthaian(),
            entity.getMadcpnn()
        };
        XJdbc.executeUpdate(cre, values);
        return entity;
    }

    @Override
    public void update(diachiphieunguoinhan entity) {
      //  throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
     Object[] values = {
            entity.getTenguoinhan(),
            entity.getDiachichitietnguoinhan(),
            entity.getSodienthoainguoinhan(),
            entity.getPhuongnguoinhan(),
            entity.getHuyennguoinhan(),
            entity.getTinhnguoinhan(),
            entity.getGhichunguoinhan(),
            entity.isTrangthaian(),
             entity.getMadcpnn(),
            entity.getIddiachiphieunguoinhan()
        };
        XJdbc.executeUpdate(update, values);
    }

    @Override
    public void deleteById(Integer id) {
      //  throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
     XJdbc.executeUpdate(dele, id);
    }

    @Override
    public List<diachiphieunguoinhan> findAll() {
       // throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    return XQuery.getBeanList(diachiphieunguoinhan.class, findall);
    }

    @Override
    public diachiphieunguoinhan findById(Integer id) {
      //  throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
      return XQuery.getSingleBean(diachiphieunguoinhan.class, findbyid,id);
    }

    @Override
    public diachiphieunguoinhan findbymadcpnn(String ma) {
      //  throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
   return XQuery.getSingleBean(diachiphieunguoinhan.class, findbymadcpnn, ma);
    }

   
}
