    package shoesvip.dao.impl;

import java.math.BigDecimal;
import java.util.*;
import shoesvip.dao.ThongKeDAO;
import shoesvip.entity.ThongKe;
import shoesvip.entity.hoadon;
import shoesvip.util.XJdbc;
import shoesvip.util.XQuery;

public class ThongKeDAOImpl implements ThongKeDAO {

    @Override
    public List<ThongKe> getDoanhThuTheoNgay(Date from, Date to) {
        String sql = """
            SELECT 
                sp.tensanpham AS tenSanPham,
                hd.mahoadon AS maHoaDon,
                hdct.soluong AS soLuong,
                hd.ngayxuathoadon AS ngayThanhToan,
                CAST(NULL AS money) AS giaNhap, -- nếu không có, dùng NULL
                hdct.dongia AS giaBan,
                hd.sotiengiamgia AS giamGia,
                hd.tongtiensaugiam AS tongTien,
                (hdct.soluong * hdct.dongia - ISNULL(hd.sotiengiamgia, 0)) AS tienLai
            FROM hoa_don hd
            JOIN hoa_don_chi_tiet hdct ON hd.idhoadon = hdct.idhoadon
            JOIN san_pham_chi_tiet spct ON spct.idsanphamchitiet = hdct.idsanphamchitiet
            JOIN san_pham sp ON sp.idsanpham = spct.idsanpham
           WHERE hd.ngayxuathoadon BETWEEN ? AND ? 
              AND hd.trangthaian = 1 
              AND hd.ngayxuathoadon IS NOT NULL
        """;

        return XQuery.getBeanList(ThongKe.class, sql, from, to);
    }

    @Override
    public List<ThongKe> findAllThongKe() {
        String sql = """
           SELECT 
                hd.mahoadon AS maHoaDon,                     
                SUM(hdct.soluong) AS soLuong,               
                CAST(hd.tongtienchuagiam AS MONEY) AS tongTienChuaGiam,  
                hd.ngayxuathoadon AS ngayThanhToan,          
                CAST(ISNULL(hd.sotiengiamgia, 0) AS MONEY) AS giamGia,  
                CAST(hd.tongtiensaugiam AS MONEY) AS tongTienSauGiam,
                -- ✅ Thêm dòng chuyển đổi trạng thái sang chuỗi
                CASE 
                    WHEN hd.trangthai = 0 THEN N'Đã thanh toán'
                    WHEN hd.trangthai = 1 THEN N'Chờ thanh toán'
                    WHEN hd.trangthai = 2 THEN N'Hủy'
                    WHEN hd.trangthai = 3 THEN N'Chờ giao hàng'
                    WHEN hd.trangthai = 4 THEN N'Đang giao hàng'
                    WHEN hd.trangthai = 5 THEN N'Giao hàng thành công '
                        WHEN hd.trangthai = 6 THEN N'Chờ xác nhận '
                        WHEN hd.trangthai = 7 THEN N'Đã xác nhận'
                    ELSE N'Không xác định'
                END AS trangThai
            FROM hoa_don hd
            JOIN hoa_don_chi_tiet hdct ON hd.idhoadon = hdct.idhoadon
            WHERE hd.trangthaian = 1 AND hd.ngayxuathoadon IS NOT NULL  and hd.trangthai in(0,2,5)
            GROUP BY hd.mahoadon, hd.ngayxuathoadon, hd.tongtienchuagiam, hd.sotiengiamgia, hd.tongtiensaugiam, hd.trangthai
            ORDER BY hd.ngayxuathoadon DESC
        """;

        return XQuery.getBeanList(ThongKe.class, sql);
    }

    @Override
    public List<ThongKe> getThongKeTheoNamVaThang(Date from, Date to) {
        String sql;

        if (from == null || to == null) {
            sql = """
                SELECT 
                    YEAR(ngayxuathoadon) AS nam,
                    MONTH(ngayxuathoadon) AS thang,
                    SUM(tongtiensaugiam) AS tongTienSauGiam
                FROM hoa_don
                WHERE trangthaian = 1 AND ngayxuathoadon IS NOT NULL
                GROUP BY YEAR(ngayxuathoadon), MONTH(ngayxuathoadon)
                HAVING SUM(tongtiensaugiam) > 0
                ORDER BY nam, thang
            """;
            return XQuery.getBeanList(ThongKe.class, sql);
        } else {
            sql = """
                SELECT 
                    YEAR(ngayxuathoadon) AS nam,
                    MONTH(ngayxuathoadon) AS thang,
                    SUM(tongtiensaugiam) AS tongTienSauGiam
                FROM hoa_don
                WHERE ngayxuathoadon BETWEEN ? AND ? AND trangthaian = 1
                GROUP BY YEAR(ngayxuathoadon), MONTH(ngayxuathoadon)
                HAVING SUM(tongtiensaugiam) > 0
                ORDER BY nam, thang
            """;
            return XQuery.getBeanList(ThongKe.class, sql, from, to);
        }
    }

   
    @Override
    public List<hoadon> bieuDo() {
        //throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
        String sql = """
                SELECT 
                    mahoadon,
                    ngayxuathoadon,
                    trangthai,
                    tongtiensaugiam AS tongTien
                FROM hoa_don
                WHERE trangthaian = 1 AND ngayxuathoadon IS NOT NULL
            """;
        return XQuery.getBeanList(hoadon.class, sql);
    }

    //throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    @Override
    public BigDecimal getTongDoanhThu(Date from, Date to) {
        String sql = """
                SELECT SUM(tongtiensaugiam)
                FROM hoa_don
                WHERE trangthaian = 1 AND trangthai = 0 or trangthai = 5 AND ngayxuathoadon BETWEEN ? AND ? AND ngayxuathoadon IS NOT NULL
            """;
        return XQuery.getBigDecimal(sql, from, to);
    }

    @Override
    public int getTongSoHoaDon(Date from, Date to) {
        String sql = """
                SELECT COUNT(*)
                FROM hoa_don
                WHERE trangthaian = 1 AND trangthai = 0 AND ngayxuathoadon BETWEEN ? AND ? AND ngayxuathoadon IS NOT NULL
            """;
        return XQuery.valueInt(sql, from, to);
    }

    @Override
    public int getTongSoKhachHang(Date from, Date to) {
        String sql = """
                SELECT COUNT(DISTINCT idkhachhang)
                FROM hoa_don
                WHERE trangthaian = 1 AND trangthai = 0 AND ngayxuathoadon BETWEEN ? AND ? AND ngayxuathoadon IS NOT NULL
            """;
        return XQuery.valueInt(sql, from, to);
    }

    @Override
    public int getTongDonHuy(Date from, Date to) {
        String sql = """
                SELECT COUNT(*) 
                FROM hoa_don 
                WHERE trangthaian = 1 AND trangthai = 2 AND ngayxuathoadon BETWEEN ? AND ? AND ngayxuathoadon IS NOT NULL
            """;
        return XQuery.valueInt(sql, from, to);
    }

    @Override
    public List<ThongKe> getTopSanPhamBanChay(Integer thang, Integer nam, Date from, Date to, int topN) {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT TOP (?) 
                sp.tensanpham AS tenSanPham,
                SUM(hdct.soluong) AS soLuongBan,
                YEAR(hd.ngayxuathoadon) AS nam
            FROM hoa_don_chi_tiet hdct
            JOIN san_pham_chi_tiet spct ON hdct.idsanphamchitiet = spct.idsanphamchitiet
            JOIN san_pham sp ON spct.idsanpham = sp.idsanpham
            JOIN hoa_don hd ON hdct.idhoadon = hd.idhoadon
            WHERE hd.trangthai != 2 AND ngayxuathoadon IS NOT NULL
        """);

        params.add(topN);

        if (thang != null) {
            sql.append(" AND MONTH(hd.ngayxuathoadon) = ? ");
            params.add(thang);
        }
        if (nam != null) {
            sql.append(" AND YEAR(hd.ngayxuathoadon) = ? ");
            params.add(nam);
        }
        if (from != null) {
            sql.append(" AND hd.ngayxuathoadon >= ? ");
            params.add(new java.sql.Date(from.getTime()));
        }
        if (to != null) {
            sql.append(" AND hd.ngayxuathoadon <= ? ");
            params.add(new java.sql.Date(to.getTime()));
        }

        sql.append(" GROUP BY sp.tensanpham, YEAR(hd.ngayxuathoadon) ");
        sql.append(" ORDER BY soLuongBan DESC");

        return XQuery.getBeanList(ThongKe.class, sql.toString(), params.toArray());
    }
@Override
public List<ThongKe> getDanhSachDonGiaoThanhCong() {
    String sql = """
        SELECT 
            hd.mahoadon AS maHoaDon,
            hd.ngayxuathoadon AS ngayThanhToan,
            CAST(hd.tongtiensaugiam AS MONEY) AS tongTienSauGiam,
            CAST(ISNULL(hd.sotiengiamgia, 0) AS MONEY) AS giamGia,
            SUM(hdct.soluong) AS soLuong,
            N'Giao thành công' AS trangThai
        FROM hoa_don hd
        JOIN hoa_don_chi_tiet hdct ON hd.idhoadon = hdct.idhoadon
        WHERE hd.trangthai = 5 AND hd.trangthaian = 1 AND hd.ngayxuathoadon IS NOT NULL
        GROUP BY hd.mahoadon, hd.ngayxuathoadon, hd.tongtiensaugiam, hd.sotiengiamgia
        ORDER BY hd.ngayxuathoadon DESC
    """;

    return XQuery.getBeanList(ThongKe.class, sql);
}

}
