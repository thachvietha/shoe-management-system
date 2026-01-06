/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package shoesvip.dao;

import java.util.List;
import shoesvip.entity.diachiphieunguoinhan;

/**
 *
 * @author Gigabyte
 */
public interface diachiphieunguoinhanDAO extends CrudDAO<diachiphieunguoinhan, Integer>{
diachiphieunguoinhan findbymadcpnn(String ma);
}
