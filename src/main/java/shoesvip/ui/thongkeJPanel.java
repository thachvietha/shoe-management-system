/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package shoesvip.ui;


import static com.sun.tools.attach.VirtualMachine.list;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import static java.nio.file.Files.list;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import static java.util.Collections.list;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.event.AncestorEvent;
import javax.swing.event.AncestorListener;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import shoesvip.controller.ThongKeController;
import shoesvip.dao.ThongKeDAO;
import shoesvip.dao.impl.ThongKeDAOImpl;
import shoesvip.entity.ThongKe;
import shoesvip.util.XDate;

/**
 *
 * @author Admin
 */


public class thongkeJPanel extends javax.swing.JPanel implements ThongKeController{

 
    DefaultTableModel model = new DefaultTableModel();
ThongKeDAO thongKeDAO = new ThongKeDAOImpl();
 List<ThongKe> TK = List.of();

    public thongkeJPanel() {
        initComponents();
        fillComboBoxNam();
            loadBieuDoDuong(); 
            dateChooserFrom.setDateFormatString("dd-MM-yyyy");
        dateChooserTo.setDateFormatString("dd-MM-yyyy");
        open();
        this.addAncestorListener(new AncestorListener() {
    @Override
    public void ancestorAdded(AncestorEvent event) {
     
       
    }

    @Override
    public void ancestorRemoved(AncestorEvent event) {}

    @Override
    public void ancestorMoved(AncestorEvent event) {}
});
//         initDate();
         loadBieuDo();
         loadThongKeTongQuan();
        initFilter();
        loadBieuDoTopSanPhamBanChay();
    }
    

private final DecimalFormatSymbols symbols = new DecimalFormatSymbols() {{
    setGroupingSeparator('.');
}};
private final DecimalFormat df = new DecimalFormat("#,###", symbols);

private String formatCurrency(BigDecimal value) {
    if (value == null) return "0 đ";
    return df.format(value) + " đ";
}
private void initFilter() {
    // Khi chọn ngày bằng chuột hoặc thay đổi bằng tay
    dateChooserFrom.getDateEditor().addPropertyChangeListener(evt -> {
        if ("date".equals(evt.getPropertyName()) || dateChooserFrom.getDate() == null) {
            reloadAllThongKe();
        }
    });

    dateChooserTo.getDateEditor().addPropertyChangeListener(evt -> {
        if ("date".equals(evt.getPropertyName()) || dateChooserTo.getDate() == null) {
            reloadAllThongKe();
        }
    });

    // Khi người dùng xóa ngày bằng bàn phím (trường hợp quan trọng!)
    ((JTextField) dateChooserFrom.getDateEditor().getUiComponent()).addCaretListener(e -> {
        if (dateChooserFrom.getDate() == null) {
            reloadAllThongKe();
        }
    });

    ((JTextField) dateChooserTo.getDateEditor().getUiComponent()).addCaretListener(e -> {
        if (dateChooserTo.getDate() == null) {
            reloadAllThongKe();
        }
    });

    // Nếu có combobox lọc
    cboThangSearch.addActionListener(e -> reloadAllThongKe());
    cboNam.addActionListener(e -> reloadAllThongKe());
}

private void fillComboBoxNam() {
    Set<Integer> namSet = new TreeSet<>(Collections.reverseOrder()); // Sắp xếp giảm dần

    List<ThongKe> list = thongKeDAO.findAllThongKe();
    for (ThongKe tk : list) {
        Date ngay = tk.getNgayThanhToan();
        Calendar cal = Calendar.getInstance();
        cal.setTime(ngay);
        namSet.add(cal.get(Calendar.YEAR));
    }

    cboNam.removeAllItems(); // Xóa item cũ
    cboNam.addItem("Tất cả"); // Tùy chọn mặc định

    for (Integer nam : namSet) {
        cboNam.addItem(nam.toString());
    }

    // ✅ Gọi fillToTable sau khi đã load xong dữ liệu
    fillToTable();
}


private void reloadAllThongKe() {
    Date from = dateChooserFrom.getDate();
    Date to = dateChooserTo.getDate();

    // Nếu cả 2 ngày đều khác null thì kiểm tra ngày hợp lệ
    if (from != null && to != null && from.after(to)) {
        JOptionPane.showMessageDialog(this, "Ngày bắt đầu không được sau ngày kết thúc!", "Lỗi ngày", JOptionPane.WARNING_MESSAGE);
        return;
    }

    // Bất kể from và to là null hay không, vẫn load lại
    fillToTable();
    loadBieuDo();
    loadThongKeTongQuan();
    loadBieuDoDuong();
    loadBieuDoTopSanPhamBanChay();
}

private void loadThongKeTongQuan() {
    Date from = dateChooserFrom.getDate();
    Date to = dateChooserTo.getDate();

    // Đảm bảo from <= to nếu cả hai được chọn
    if (from != null && to != null && from.after(to)) {
        JOptionPane.showMessageDialog(this, "Ngày bắt đầu không được sau ngày kết thúc!", "Lỗi", JOptionPane.WARNING_MESSAGE);
        return;
    }

    String thangStr = (String) cboThangSearch.getSelectedItem();
    Integer thang = (thangStr == null || "Tất cả".equals(thangStr)) ? null : Integer.parseInt(thangStr);

    String namStr = (String) cboNam.getSelectedItem();
    Integer nam = (namStr == null || "Tất cả".equals(namStr)) ? null : Integer.parseInt(namStr);

    List<ThongKe> list = thongKeDAO.findAllThongKe();

    BigDecimal doanhThu = BigDecimal.ZERO;
    int hoaDon = 0, khachHang = 0, donHuy = 0;

    for (ThongKe tk : list) {
        Date ngay = tk.getNgayThanhToan();
        if (ngay == null) continue;

        Calendar cal = Calendar.getInstance();
        cal.setTime(ngay);

        // lọc theo khoảng ngày
        if (from != null && ngay.before(from)) continue;
        if (to != null && ngay.after(to)) continue;

        // lọc theo tháng
        if (thang != null && (cal.get(Calendar.MONTH) + 1) != thang) continue;

        // lọc theo năm
        if (nam != null && cal.get(Calendar.YEAR) != nam) continue;

        if ("Hủy".equalsIgnoreCase(tk.getTrangThai())) {
            donHuy++;
            continue;
        }

        doanhThu = doanhThu.add(tk.getTongTienSauGiam());
        hoaDon++;
        khachHang++; // có thể sau này sẽ cần xét theo mã KH duy nhất
    }

    lblDoangThu.setText(formatCurrency(doanhThu));
    lblHoaDon.setText(String.valueOf(hoaDon));
    lblKhachHang.setText(String.valueOf(khachHang));
    lblTongdonhuy.setText(String.valueOf(donHuy));
}


private void loadBieuDo() {
    DefaultCategoryDataset dataset = new DefaultCategoryDataset();

    String thangStr = (String) cboThangSearch.getSelectedItem();
    String namStr = (String) cboNam.getSelectedItem();

    Integer thang = (thangStr == null || thangStr.equals("Tất cả")) ? null : Integer.parseInt(thangStr);
    Integer nam = (namStr == null || namStr.equals("Tất cả")) ? null : Integer.parseInt(namStr);

    Date from = dateChooserFrom.getDate();
    Date to = dateChooserTo.getDate();

    if (from != null && to != null && from.after(to)) {
        JOptionPane.showMessageDialog(this, "Ngày bắt đầu không được sau ngày kết thúc!", "Lỗi", JOptionPane.WARNING_MESSAGE);
        return;
    }

    List<ThongKe> list = thongKeDAO.findAllThongKe();

    // Map<Năm, Map<Tháng, DoanhThu>>
    Map<Integer, Map<Integer, BigDecimal>> dataMap = new TreeMap<>();

    for (ThongKe tk : list) {
        Date ngay = tk.getNgayThanhToan();
        if (ngay == null || "Hủy".equalsIgnoreCase(tk.getTrangThai())) continue;

        // Bổ sung lọc theo from - to
        if (from != null && ngay.before(from)) continue;
        if (to != null && ngay.after(to)) continue;

        Calendar cal = Calendar.getInstance();
        cal.setTime(ngay);
        int tkThang = cal.get(Calendar.MONTH) + 1;
        int tkNam = cal.get(Calendar.YEAR);

        if (nam != null && tkNam != nam) continue;
        if (thang != null && tkThang != thang) continue;

        BigDecimal tongTien = tk.getTongTienSauGiam();

        dataMap.putIfAbsent(tkNam, new HashMap<>());
        Map<Integer, BigDecimal> thangMap = dataMap.get(tkNam);
        thangMap.put(tkThang, thangMap.getOrDefault(tkThang, BigDecimal.ZERO).add(tongTien));
    }

    // Đưa vào dataset
    for (Map.Entry<Integer, Map<Integer, BigDecimal>> entryNam : dataMap.entrySet()) {
        Integer namKey = entryNam.getKey();
        Map<Integer, BigDecimal> thangMap = entryNam.getValue();

        if (thang != null) {
            BigDecimal value = thangMap.getOrDefault(thang, BigDecimal.ZERO);
            dataset.addValue(value, "Năm " + namKey, "Tháng " + thang);
        } else {
            for (int i = 1; i <= 12; i++) {
                BigDecimal value = thangMap.getOrDefault(i, BigDecimal.ZERO);
                dataset.addValue(value, "Năm " + namKey, "Tháng " + i);
            }
        }
    }

    JFreeChart chart = ChartFactory.createBarChart(
        "Biểu đồ doanh thu theo tháng và năm", 
        "Tháng", 
        "Doanh thu (VNĐ)",
        dataset, 
        PlotOrientation.VERTICAL, 
        true,
        true, 
        false
    );

    CategoryPlot plot = chart.getCategoryPlot();
    plot.setBackgroundPaint(Color.WHITE);
    plot.setRangeGridlinePaint(Color.LIGHT_GRAY);

    // Format tiền VNĐ
    NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
    rangeAxis.setNumberFormatOverride(new DecimalFormat("#,##0"));

    ChartPanel chartPanel = new ChartPanel(chart);
    panel_bieuDo.removeAll();
    panel_bieuDo.setLayout(new BorderLayout());
    panel_bieuDo.add(chartPanel, BorderLayout.CENTER);
    panel_bieuDo.validate();
    panel_bieuDo.repaint();
}


private void loadBieuDoDuong() {
    Date from = dateChooserFrom.getDate();
    Date to = dateChooserTo.getDate();

    if (from != null && to != null && from.after(to)) {
        JOptionPane.showMessageDialog(this, "Ngày bắt đầu không được sau ngày kết thúc!", "Lỗi", JOptionPane.WARNING_MESSAGE);
        return;
    }

    String thangStr = (String) cboThangSearch.getSelectedItem();
    String namStr = (String) cboNam.getSelectedItem();

    Integer thang = (thangStr == null || thangStr.equals("Tất cả")) ? null : Integer.parseInt(thangStr);
    Integer nam = (namStr == null || namStr.equals("Tất cả")) ? null : Integer.parseInt(namStr);

    DefaultCategoryDataset dataset = new DefaultCategoryDataset();
    List<ThongKe> thongKeList = thongKeDAO.getThongKeTheoNamVaThang(from, to);

    // Map<Năm, Map<Tháng, DoanhThu>>
    Map<Integer, Map<Integer, BigDecimal>> dataMap = new TreeMap<>();

    for (ThongKe tk : thongKeList) {
        if ("Hủy".equalsIgnoreCase(tk.getTrangThai())) continue;

        if (thang != null && !tk.getThang().equals(thang)) continue;
        if (nam != null && !tk.getNam().equals(nam)) continue;

        int thangTK = tk.getThang();
        int namTK = tk.getNam();
        BigDecimal doanhThu = tk.getTongTienSauGiam();

        dataMap.putIfAbsent(namTK, new HashMap<>());
        Map<Integer, BigDecimal> thangMap = dataMap.get(namTK);

        thangMap.put(thangTK, thangMap.getOrDefault(thangTK, BigDecimal.ZERO).add(doanhThu));
    }

    // Thêm dữ liệu vào dataset
    for (Map.Entry<Integer, Map<Integer, BigDecimal>> entryNam : dataMap.entrySet()) {
        Integer namKey = entryNam.getKey();
        Map<Integer, BigDecimal> thangMap = entryNam.getValue();

        for (int i = 1; i <= 12; i++) {
            BigDecimal doanhThu = thangMap.getOrDefault(i, BigDecimal.ZERO);
            String labelThang = "Tháng " + i;
            dataset.addValue(doanhThu, "Năm " + namKey, labelThang);
        }
    }

    JFreeChart lineChart = ChartFactory.createLineChart(
        "Biểu đồ doanh thu theo tháng và năm",
        "Tháng",
        "Doanh thu (VNĐ)",
        dataset,
        PlotOrientation.VERTICAL,
        true, true, false
    );

    // Tùy chỉnh giao diện
    CategoryPlot plot = lineChart.getCategoryPlot();
    plot.setBackgroundPaint(Color.WHITE);
    plot.setRangeGridlinePaint(Color.GRAY);

    // Format tiền
    NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
    rangeAxis.setNumberFormatOverride(new DecimalFormat("#,##0"));

    ChartPanel chartPanel = new ChartPanel(lineChart);
    chartPanel.setPreferredSize(panel_bieudoduong.getSize());

    panel_bieudoduong.removeAll();
    panel_bieudoduong.setLayout(new BorderLayout());
    panel_bieudoduong.add(chartPanel, BorderLayout.CENTER);
    panel_bieudoduong.validate();
    panel_bieudoduong.repaint();
}

private void loadBieuDoTopSanPhamBanChay() {
       Date from = dateChooserFrom.getDate();
    Date to = dateChooserTo.getDate();

    if (from != null && to != null && from.after(to)) {
        JOptionPane.showMessageDialog(this, "Ngày bắt đầu không được sau ngày kết thúc!", "Lỗi", JOptionPane.WARNING_MESSAGE);
        return;
    }
    String thangStr = (String) cboThangSearch.getSelectedItem();
    String namStr = (String) cboNam.getSelectedItem();

    Integer thang = (thangStr == null || thangStr.equals("Tất cả")) ? null : Integer.parseInt(thangStr);
    Integer nam = (namStr == null || namStr.equals("Tất cả")) ? null : Integer.parseInt(namStr);

    DefaultCategoryDataset dataset = new DefaultCategoryDataset();

    // Lấy top sản phẩm theo điều kiện lọc
    List<ThongKe> topList = thongKeDAO.getTopSanPhamBanChay(thang, nam, from, to, 5); // top 5
System.out.println("=== Top sản phẩm bán chạy ===");
for (ThongKe sp : topList) {
    System.out.println(sp.getTenSanPham() + " - SL: " + sp.getSoLuongBan() + " - Năm: " + sp.getNam());
}
    for (ThongKe sp : topList) {
        if (sp.getSoLuongBan() == null || sp.getTenSanPham() == null || sp.getNam() == null) continue;

        String seriesName = "Năm " + sp.getNam(); // phân biệt theo năm
        dataset.addValue(sp.getSoLuongBan(), seriesName, sp.getTenSanPham());
    }

    JFreeChart barChart = ChartFactory.createBarChart(
        "Top 5 sản phẩm bán chạy" + (thang != null ? " - Tháng " + thang : "") + (nam != null ? " - Năm " + nam : ""),
        "Sản phẩm",
        "Số lượng bán",
        dataset,
        PlotOrientation.VERTICAL,
        true, true, false
    );

    CategoryPlot plot = barChart.getCategoryPlot();
    plot.setBackgroundPaint(Color.WHITE);
    plot.setRangeGridlinePaint(Color.GRAY);

    NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
    rangeAxis.setStandardTickUnits(NumberAxis.createIntegerTickUnits());

    BarRenderer renderer = (BarRenderer) plot.getRenderer();

int seriesCount = dataset.getRowCount(); // mỗi series = mỗi "Năm"
for (int i = 0; i < seriesCount; i++) {
    String seriesKey = dataset.getRowKey(i).toString();
    if ("Năm 2025".equals(seriesKey)) {
        renderer.setSeriesPaint(i, new Color(0, 153, 255)); // xanh
    } else if ("Năm 2024".equals(seriesKey)) {
        renderer.setSeriesPaint(i, new Color(255, 102, 102)); // đỏ
    } else {
        renderer.setSeriesPaint(i, Color.GRAY);
    }
}



    ChartPanel chartPanel = new ChartPanel(barChart);
    chartPanel.setPreferredSize(panel_bieuDotop.getSize());

    panel_bieuDotop.removeAll();
    panel_bieuDotop.setLayout(new BorderLayout());
    panel_bieuDotop.add(chartPanel, BorderLayout.CENTER);
    panel_bieuDotop.validate();
    panel_bieuDotop.repaint();
}  
  
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTabbedPane1 = new javax.swing.JTabbedPane();
        panel_bieuDo = new javax.swing.JPanel();
        a = new javax.swing.JPanel();
        panel_bieudoduong = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        panel_bieuDotop = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblThongKeLichSu = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        lblHoaDon = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        cboThangSearch = new javax.swing.JComboBox<>();
        jLabel7 = new javax.swing.JLabel();
        dateChooserTo = new com.toedter.calendar.JDateChooser();
        jLabel6 = new javax.swing.JLabel();
        dateChooserFrom = new com.toedter.calendar.JDateChooser();
        jLabel5 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        cboNam = new javax.swing.JComboBox<>();
        jPanel3 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        lblKhachHang = new javax.swing.JLabel();
        jPanel8 = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        lblTongdonhuy = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        lblDoangThu = new javax.swing.JLabel();

        setBackground(new java.awt.Color(255, 255, 255));

        jTabbedPane1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204), 2));

        panel_bieuDo.setBackground(new java.awt.Color(255, 255, 255));

        javax.swing.GroupLayout panel_bieuDoLayout = new javax.swing.GroupLayout(panel_bieuDo);
        panel_bieuDo.setLayout(panel_bieuDoLayout);
        panel_bieuDoLayout.setHorizontalGroup(
            panel_bieuDoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1691, Short.MAX_VALUE)
        );
        panel_bieuDoLayout.setVerticalGroup(
            panel_bieuDoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 479, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("Biểu đồ cột", panel_bieuDo);

        javax.swing.GroupLayout panel_bieudoduongLayout = new javax.swing.GroupLayout(panel_bieudoduong);
        panel_bieudoduong.setLayout(panel_bieudoduongLayout);
        panel_bieudoduongLayout.setHorizontalGroup(
            panel_bieudoduongLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1691, Short.MAX_VALUE)
        );
        panel_bieudoduongLayout.setVerticalGroup(
            panel_bieudoduongLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 479, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout aLayout = new javax.swing.GroupLayout(a);
        a.setLayout(aLayout);
        aLayout.setHorizontalGroup(
            aLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panel_bieudoduong, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        aLayout.setVerticalGroup(
            aLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panel_bieudoduong, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("Biểu đồ đường", a);

        javax.swing.GroupLayout panel_bieuDotopLayout = new javax.swing.GroupLayout(panel_bieuDotop);
        panel_bieuDotop.setLayout(panel_bieuDotopLayout);
        panel_bieuDotopLayout.setHorizontalGroup(
            panel_bieuDotopLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1691, Short.MAX_VALUE)
        );
        panel_bieuDotopLayout.setVerticalGroup(
            panel_bieuDotopLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 479, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panel_bieuDotop, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panel_bieuDotop, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("Sản phẩm bán chạy", jPanel5);

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));

        tblThongKeLichSu.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "STT", "Mã hóa đơn", "Số lượng", "Tổng tiền chưa giảm", "Ngày thanh toán", "Số tiền giảm giá", "Tổng tiền sau giảm", "Trạng thái"
            }
        ));
        tblThongKeLichSu.setRowHeight(45);
        tblThongKeLichSu.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblThongKeLichSuMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tblThongKeLichSu);
        if (tblThongKeLichSu.getColumnModel().getColumnCount() > 0) {
            tblThongKeLichSu.getColumnModel().getColumn(0).setMaxWidth(40);
            tblThongKeLichSu.getColumnModel().getColumn(1).setMinWidth(100);
            tblThongKeLichSu.getColumnModel().getColumn(1).setPreferredWidth(100);
            tblThongKeLichSu.getColumnModel().getColumn(1).setMaxWidth(100);
            tblThongKeLichSu.getColumnModel().getColumn(2).setMinWidth(100);
            tblThongKeLichSu.getColumnModel().getColumn(2).setPreferredWidth(100);
            tblThongKeLichSu.getColumnModel().getColumn(2).setMaxWidth(100);
        }

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                .addContainerGap(33, Short.MAX_VALUE)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 1641, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(17, 17, 17))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 437, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(21, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Lịch sử doanh số", jPanel6);

        jPanel2.setBackground(new java.awt.Color(255, 183, 77));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/hoadon2.png"))); // NOI18N
        jLabel2.setText("Tổng hóa Đơn");
        jLabel2.setPreferredSize(new java.awt.Dimension(207, 49));

        lblHoaDon.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblHoaDon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 194, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblHoaDon, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblHoaDon, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(26, Short.MAX_VALUE))
        );

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setBorder(javax.swing.BorderFactory.createTitledBorder(""));

        cboThangSearch.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", " " }));
        cboThangSearch.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cboThangSearchItemStateChanged(evt);
            }
        });
        cboThangSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboThangSearchActionPerformed(evt);
            }
        });

        jLabel7.setText("Tháng:");

        jLabel6.setText("Ngày bắt đầu:");

        jLabel5.setText("Ngày bắt đầu:");

        jLabel8.setText("Năm :");

        cboNam.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "" }));
        cboNam.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cboNamItemStateChanged(evt);
            }
        });
        cboNam.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboNamActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 77, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(dateChooserFrom, javax.swing.GroupLayout.PREFERRED_SIZE, 401, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(80, 80, 80)
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 77, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(dateChooserTo, javax.swing.GroupLayout.PREFERRED_SIZE, 400, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel7)
                .addGap(18, 18, 18)
                .addComponent(cboThangSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(87, 87, 87)
                .addComponent(jLabel8)
                .addGap(18, 18, 18)
                .addComponent(cboNam, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(28, 28, 28))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addContainerGap(25, Short.MAX_VALUE)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(dateChooserFrom, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(cboThangSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel8)
                            .addComponent(cboNam, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel7))
                        .addComponent(dateChooserTo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(15, 15, 15))
        );

        jPanel3.setBackground(new java.awt.Color(255, 183, 77));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/KhachHang.png"))); // NOI18N
        jLabel3.setText("Tổng khách Hàng");

        lblKhachHang.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblKhachHang.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, 211, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(lblKhachHang, javax.swing.GroupLayout.PREFERRED_SIZE, 177, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblKhachHang, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(26, Short.MAX_VALUE))
        );

        jPanel8.setBackground(new java.awt.Color(255, 183, 77));

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel9.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/Pay.png"))); // NOI18N
        jLabel9.setText("Tổng đơn hủy");

        lblTongdonhuy.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTongdonhuy.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel8Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(lblTongdonhuy, javax.swing.GroupLayout.PREFERRED_SIZE, 177, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(14, Short.MAX_VALUE))
                    .addGroup(jPanel8Layout.createSequentialGroup()
                        .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addContainerGap())))
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblTongdonhuy, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(32, Short.MAX_VALUE))
        );

        jPanel1.setBackground(new java.awt.Color(255, 183, 77));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/Thongke2.png"))); // NOI18N
        jLabel1.setText("Tổng doanh Thu");

        lblDoangThu.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblDoangThu.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, 207, Short.MAX_VALUE)
                    .addComponent(lblDoangThu, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblDoangThu, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(27, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(131, 131, 131)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(238, 238, 238)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 209, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(193, 193, 193)
                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(149, 149, 149))
            .addGroup(layout.createSequentialGroup()
                .addContainerGap(43, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jTabbedPane1)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(57, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(33, 33, 33)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(49, 49, 49)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(47, 47, 47)
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 518, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(64, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void cboThangSearchItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cboThangSearchItemStateChanged
        // TODO add your handling code here:
       
    }//GEN-LAST:event_cboThangSearchItemStateChanged

    private void tblThongKeLichSuMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblThongKeLichSuMouseClicked
       // TODO add your handling code here:
    }//GEN-LAST:event_tblThongKeLichSuMouseClicked

    private void cboThangSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboThangSearchActionPerformed
    fillToTable(); 
    loadBieuDo();
loadThongKeTongQuan();
loadBieuDoDuong();
loadBieuDoTopSanPhamBanChay();// TODO add your handling code here:
    }//GEN-LAST:event_cboThangSearchActionPerformed

    private void cboNamItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cboNamItemStateChanged
      
        // TODO add your handling code here:
    }//GEN-LAST:event_cboNamItemStateChanged

    private void cboNamActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboNamActionPerformed
     fillToTable(); 
    loadBieuDo();
loadThongKeTongQuan();
loadBieuDoDuong();
loadBieuDoTopSanPhamBanChay();
        // TODO add your handling code here:
    }//GEN-LAST:event_cboNamActionPerformed

    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel a;
    private javax.swing.JComboBox<String> cboNam;
    private javax.swing.JComboBox<String> cboThangSearch;
    private com.toedter.calendar.JDateChooser dateChooserFrom;
    private com.toedter.calendar.JDateChooser dateChooserTo;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JLabel lblDoangThu;
    private javax.swing.JLabel lblHoaDon;
    private javax.swing.JLabel lblKhachHang;
    private javax.swing.JLabel lblTongdonhuy;
    private javax.swing.JPanel panel_bieuDo;
    private javax.swing.JPanel panel_bieuDotop;
    private javax.swing.JPanel panel_bieudoduong;
    private javax.swing.JTable tblThongKeLichSu;
    // End of variables declaration//GEN-END:variables

  

    @Override
    public void open() {
        //throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    fillToTable();
    }

    @Override
    public void setForm(ThongKe entity) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

   @Override
public ThongKe getForm() {
    int selectedRow = tblThongKeLichSu.getSelectedRow();
    if (selectedRow == -1) {
        return null; // Không có dòng nào được chọn
    }

    ThongKe tk = new ThongKe();
    tk.setTenSanPham(tblThongKeLichSu.getValueAt(selectedRow, 0).toString());
    tk.setMaHoaDon(tblThongKeLichSu.getValueAt(selectedRow, 1).toString());
    tk.setSoLuong(Integer.parseInt(tblThongKeLichSu.getValueAt(selectedRow, 2).toString()));

    String tongTienChuaGiamStr = tblThongKeLichSu.getValueAt(selectedRow, 3).toString().replace(" đ", "").replace(".", "");
    String giamGiaStr = tblThongKeLichSu.getValueAt(selectedRow, 5).toString().replace(" đ", "").replace(".", "");
    String giaBanStr = tblThongKeLichSu.getValueAt(selectedRow, 6).toString().replace(" đ", "").replace(".", "");
    String tongTienSauGiamStr = tblThongKeLichSu.getValueAt(selectedRow, 7).toString().replace(" đ", "").replace(".", "");
    String tienLaiStr = tblThongKeLichSu.getValueAt(selectedRow, 8).toString().replace(" đ", "").replace(".", "");
String trangThai = tblThongKeLichSu.getValueAt(selectedRow, 9).toString();
    try {
        tk.setNgayThanhToan(new SimpleDateFormat("dd-MM-yyyy").parse(tblThongKeLichSu.getValueAt(selectedRow, 4).toString()));
    } catch (ParseException e) {
        e.printStackTrace();
        tk.setNgayThanhToan(null);
    }

    tk.setTongTienChuaGiam(new BigDecimal(tongTienChuaGiamStr));
    tk.setGiamGia(new BigDecimal(giamGiaStr));
    tk.setGiaBan(new BigDecimal(giaBanStr));
    tk.setTongTienSauGiam(new BigDecimal(tongTienSauGiamStr));
    tk.setTienLai(new BigDecimal(tienLaiStr));
tk.setTrangThai(trangThai);
    return tk;
}

    @Override
    public void edit() {
     //   throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    ThongKe tk = getForm();
        if (tk != null) {
            setForm(tk);
        }
    }

    @Override
    public void create() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void update() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void delete() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void setEditable(boolean editable) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void checkAll() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void uncheckAll() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void deleteCheckedItems() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void moveFirst() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void movePrevious() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void moveNext() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void moveLast() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void moveTo(int rowIndex) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
@Override
public void fillToTable() {
    DefaultTableModel model = (DefaultTableModel) tblThongKeLichSu.getModel();
    model.setRowCount(0); // Xóa dữ liệu cũ

    String thangStr = (String) cboThangSearch.getSelectedItem();
    String namStr = (String) cboNam.getSelectedItem();

    Integer thang = (thangStr != null && !thangStr.equals("Tất cả")) ? Integer.parseInt(thangStr) : null;
    Integer nam = (namStr != null && !namStr.equals("Tất cả")) ? Integer.parseInt(namStr) : null;

    Date from = dateChooserFrom.getDate();
    Date to = dateChooserTo.getDate();

    List<ThongKe> list = thongKeDAO.findAllThongKe();
int stt=1;
    for (ThongKe tk : list) {
        
        boolean match = true;

        Date ngayThanhToan = tk.getNgayThanhToan();
        if (ngayThanhToan == null) continue;

        Calendar cal = Calendar.getInstance();
        cal.setTime(ngayThanhToan);

        int tkThang = cal.get(Calendar.MONTH) + 1;
        int tkNam = cal.get(Calendar.YEAR);

        // Lọc theo tháng
        if (thang != null && tkThang != thang) {
            match = false;
        }

        // Lọc theo năm
        if (nam != null && tkNam != nam) {
            match = false;
        }

        // Lọc theo khoảng ngày
        if (from != null && to != null) {
            if (ngayThanhToan.before(from) || ngayThanhToan.after(to)) {
                match = false;
            }
        }



        if (match) {
            
            model.addRow(new Object[]{
                stt++,
                tk.getMaHoaDon(),
                tk.getSoLuong(),
                formatCurrency(tk.getTongTienChuaGiam()),
                XDate.format(tk.getNgayThanhToan(), XDate.PATTERN_FULL_rever),
                formatCurrency(tk.getGiamGia()),
                formatCurrency(tk.getTongTienSauGiam()),
               tk.getTrangThai()
            });
        }
    }
}


    @Override
    public List<ThongKe> getThongKeTheoNamVaThang(Date from, Date to) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
   
}
}
