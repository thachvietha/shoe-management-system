/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package shoesvip.ui;

import java.awt.Color;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Formatter;
import java.util.List;
import java.util.Random;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.text.PlainDocument;
import org.apache.commons.codec.language.DaitchMokotoffSoundex;
import org.jdesktop.swingx.autocomplete.AutoCompleteDecorator;
import org.jdesktop.swingx.prompt.PromptSupport;
import shoesvip.dao.diachikhachhangDAO;
import shoesvip.dao.diachiphieunguoinhanDAO;
import shoesvip.dao.impl.diachikhachhangDAOImpl;
import shoesvip.dao.impl.diachiphieunguoinhanDAOImpl;
import shoesvip.dao.impl.khachhangDAOImpl;
import shoesvip.dao.impl.nhanvienDAOImpl;
import shoesvip.dao.khachhangDAO;
import shoesvip.dao.nhanvienDAO;
import shoesvip.entity.diachikhachhang;
import shoesvip.entity.diachiphieunguoinhan;
import shoesvip.entity.khachhang;
import shoesvip.entity.nhanvien;
import shoesvip.util.XDate;
import shoesvip.util.XDialog;

/**
 *
 * @author Admin
 */
public class thongtindiachiphieunguoinhanJDialog extends javax.swing.JDialog {

    private DefaultTableModel mol = new DefaultTableModel();
    private int index = -1;
    List<diachiphieunguoinhan> listdcnn = List.of();
    diachiphieunguoinhanDAO dctpnnDAO = new diachiphieunguoinhanDAOImpl();
    private diachiphieunguoinhan selectedDCPN;
    private banhangJPanel panel;
    private diachiphieunguoinhan dcpnhduocchon = null;

    public diachiphieunguoinhan getDCPNDuocChon() {
        return dcpnhduocchon;
    }

    /**
     * Creates new form thongtinkhachhangJDialog
     */
    public thongtindiachiphieunguoinhanJDialog(java.awt.Frame parent, boolean modal, banhangJPanel panel) {
        super(parent, modal);
        initComponents();
        this.panel = panel;
        this.setLocationRelativeTo(null);
        this.fillTable();
        PromptSupport.setPrompt("Tìm kiếm số điện thoại ...", txt_timkiem);
        txt_timkiem.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                timKiemTheoTen();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                timKiemTheoTen();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                timKiemTheoTen();
            }

            private void timKiemTheoTen() {

                timKiemLocNoiBo(listdcnn, txt_timkiem.getText());
                filltoall(listdcnn);
            }
        });
        // Gắn filter vào trường nhập số
        PlainDocument doc = (PlainDocument) txt_timkiem.getDocument();
        doc.setDocumentFilter(new NumericFilter());

    }

    public void fillTable() {
        mol = (DefaultTableModel) tbl_diachiphieunguoinhan.getModel();
        mol.setRowCount(0);
        listdcnn = dctpnnDAO.findAll();
        int stt = 0;

        for (diachiphieunguoinhan dc : listdcnn) {
            mol.addRow(new Object[]{++stt, dc.getMadcpnn(), dc.getTenguoinhan(), dc.getSodienthoainguoinhan(), dc.getDiachichitietnguoinhan(), dc.getPhuongnguoinhan(), dc.getHuyennguoinhan(), dc.getTinhnguoinhan()});

        }
    }

    void filltoall(List<diachiphieunguoinhan> a) {
        mol = (DefaultTableModel) tbl_diachiphieunguoinhan.getModel();
        mol.setRowCount(0);
        int stt = 0;

        for (diachiphieunguoinhan dc : a) {
            mol.addRow(new Object[]{++stt, dc.getMadcpnn(), dc.getTenguoinhan(), dc.getSodienthoainguoinhan(), dc.getDiachichitietnguoinhan(), dc.getPhuongnguoinhan(), dc.getHuyennguoinhan(), dc.getTinhnguoinhan()});

        }
    }

    public List<diachiphieunguoinhan> timKiemLocNoiBo(List<diachiphieunguoinhan> danhSachGoc, String chuoiTim) {
        String[] tuKhoaMang = chuoiTim.trim().toLowerCase().split("[\\s\\-]+");
        List<diachiphieunguoinhan> ketQua = new ArrayList<>();

        for (diachiphieunguoinhan dc : danhSachGoc) {
            String hoten = dc.getTenguoinhan().toLowerCase();
            String sdt = dc.getSodienthoainguoinhan();

            boolean khopHet = true;
            for (String tu : tuKhoaMang) {
                if (!(hoten.contains(tu) || sdt.contains(tu))) {
                    khopHet = false;
                    break;
                }
            }

            if (khopHet) {
                ketQua.add(dc);
            }
        }

        return ketQua;
    }

    public void setform(diachiphieunguoinhan entity) {
        txt_tennn.setText(entity.getTenguoinhan());
        txt_sdtnn.setText(entity.getSodienthoainguoinhan());
        txt_dcttnn.setText(entity.getDiachichitietnguoinhan());
        txt_px.setText(entity.getPhuongnguoinhan());
        txt_qh.setText(entity.getHuyennguoinhan());
        txt_tinh.setText(entity.getTinhnguoinhan());

    }

//    public khachhang getform() {
//       
//    }
    public void edit() {
        diachiphieunguoinhan dc = listdcnn.get(tbl_diachiphieunguoinhan.getSelectedRow());
        setform(dc);
    }

    private boolean validateDiaChiInput(String ten, String sdt, String diaChiChiTiet, String phuong, String huyen, String tinh) {
        // Regex: Cho phép chữ, số, khoảng trắng, dấu gạch nối (cho tên địa phương)
        String regexTenDiaPhuong = "[\\p{L}\\d\\s\\-]+";

        // 1. Kiểm tra tên người
        if (ten == null || ten.trim().isEmpty()) {
            XDialog.alert("Vui lòng nhập tên người.");
            return false;
        }
        if (!ten.matches("[\\p{L}\\s]+")) {
            XDialog.alert("Tên người chỉ được chứa chữ cái và khoảng trắng.");
            return false;
        }

        // 2. Kiểm tra số điện thoại di động (03, 05, 07, 08, 09)
        if (sdt == null || sdt.trim().isEmpty()) {
            XDialog.alert("Vui lòng nhập số điện thoại.");
            return false;
        }
        if (!sdt.matches("^(03|05|07|08|09)\\d{8}$")) {
            XDialog.alert("Số điện thoại không hợp lệ! Phải có 10 chữ số và bắt đầu bằng 03, 05, 07, 08 hoặc 09.");
            return false;
        }

        // 3. Kiểm tra địa chỉ chi tiết
        if (diaChiChiTiet == null || diaChiChiTiet.trim().isEmpty()) {
            XDialog.alert("Vui lòng nhập địa chỉ chi tiết.");
            return false;
        }

        // 4. Kiểm tra phường/xã
        if (phuong == null || phuong.trim().isEmpty()) {
            XDialog.alert("Vui lòng nhập tên phường/xã.");
            return false;
        }
        if (!phuong.matches(regexTenDiaPhuong)) {
            XDialog.alert("Tên phường/xã không hợp lệ.");
            return false;
        }

        // 5. Kiểm tra quận/huyện
        if (huyen == null || huyen.trim().isEmpty()) {
            XDialog.alert("Vui lòng nhập tên quận/huyện.");
            return false;
        }
        if (!huyen.matches(regexTenDiaPhuong)) {
            XDialog.alert("Tên quận/huyện không hợp lệ.");
            return false;
        }

        // 6. Kiểm tra tỉnh/thành phố
        if (tinh == null || tinh.trim().isEmpty()) {
            XDialog.alert("Vui lòng nhập tên tỉnh/thành phố.");
            return false;
        }
        if (!tinh.matches(regexTenDiaPhuong)) {
            XDialog.alert("Tên tỉnh/thành phố không hợp lệ.");
            return false;
        }

        return true; // Hợp lệ
    }

    public void create() {
        if (XDialog.confirm("Bạn có muốn thêm địa chỉ nhận hàng không?")) {
            diachiphieunguoinhan dc = getform();
            if (dc != null) {
                dctpnnDAO.create(dc);
                fillTable();
                clear();
                Tabs.setSelectedIndex(0);
            }
        }
    }

    void clear() {
        txt_tennn.setText("");
        txt_sdtnn.setText("");
        txt_dcttnn.setText("");
        txt_px.setText("");
        txt_qh.setText("");
        txt_tinh.setText("");
    }

    public diachiphieunguoinhan getform() {
        String ma = maDCPNN();
        String ten = txt_tennn.getText();
        String sdt = txt_sdtnn.getText();
        String dctt = txt_dcttnn.getText();
        String px = txt_px.getText();
        String qh = txt_qh.getText();
        String tinh = txt_tinh.getText();
        if (validateDiaChiInput(ten, sdt, dctt, px, qh, tinh)) {
            return new diachiphieunguoinhan(ten, dctt, sdt, px, qh, tinh, null, true, ma);
        }

        return null;
    }

    public diachiphieunguoinhan getform1() {
        String ma = (String) tbl_diachiphieunguoinhan.getValueAt(tbl_diachiphieunguoinhan.getSelectedRow(), 1);
        int id = dctpnnDAO.findbymadcpnn(ma).getIddiachiphieunguoinhan();
        String ten = txt_tennn.getText();
        String sdt = txt_sdtnn.getText();
        String dctt = txt_dcttnn.getText();
        String px = txt_px.getText();
        String qh = txt_qh.getText();
        String tinh = txt_tinh.getText();
        if (validateDiaChiInput(ten, sdt, dctt, px, qh, tinh)) {
            return new diachiphieunguoinhan(id, ten, dctt, sdt, px, qh, tinh, null, true, ma);
        }

        return null;
    }

    public void update() {
        if (XDialog.confirm("Bạn có muốn cập nhật địa chỉ nhận hàng không?")) {
            diachiphieunguoinhan dc = getform1();
            if (dc != null) {
                dctpnnDAO.update(dc);
                fillTable();
                clear();
                Tabs.setSelectedIndex(0);
            }
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        Tabs = new javax.swing.JTabbedPane();
        pnlthongtinkhachhang = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tbl_diachiphieunguoinhan = new javax.swing.JTable();
        jPanel5 = new javax.swing.JPanel();
        btn_chon = new javax.swing.JButton();
        txt_timkiem = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        pnlthietlapthongtinkhachhang = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        txt_tennn = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        txt_sdtnn = new javax.swing.JTextField();
        txt_dcttnn = new javax.swing.JTextField();
        txt_px = new javax.swing.JTextField();
        txt_qh = new javax.swing.JTextField();
        txt_tinh = new javax.swing.JTextField();
        btn_them = new javax.swing.JButton();
        btn_capnhat = new javax.swing.JButton();
        btn_lammoi = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(242, 242, 242)));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 39, Short.MAX_VALUE)
        );

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204)));

        tbl_diachiphieunguoinhan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "STT", "Mã DCPNN", "Tên người nhận", "Số điện thoại", "Địa chỉ chi tiết", "Phường/Xã", "Quận/Huyện", "Tỉnh thành"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, true, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tbl_diachiphieunguoinhan.setRowHeight(40);
        tbl_diachiphieunguoinhan.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tbl_diachiphieunguoinhanMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tbl_diachiphieunguoinhan);
        if (tbl_diachiphieunguoinhan.getColumnModel().getColumnCount() > 0) {
            tbl_diachiphieunguoinhan.getColumnModel().getColumn(0).setMinWidth(50);
            tbl_diachiphieunguoinhan.getColumnModel().getColumn(0).setPreferredWidth(50);
            tbl_diachiphieunguoinhan.getColumnModel().getColumn(0).setMaxWidth(50);
            tbl_diachiphieunguoinhan.getColumnModel().getColumn(3).setMinWidth(100);
            tbl_diachiphieunguoinhan.getColumnModel().getColumn(3).setPreferredWidth(100);
            tbl_diachiphieunguoinhan.getColumnModel().getColumn(3).setMaxWidth(100);
        }

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));

        btn_chon.setBackground(new java.awt.Color(255, 183, 77));
        btn_chon.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_chon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/click (1).png"))); // NOI18N
        btn_chon.setText("Chọn");
        btn_chon.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_chonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(357, 357, 357)
                .addComponent(btn_chon, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addContainerGap(32, Short.MAX_VALUE)
                .addComponent(btn_chon, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24))
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jScrollPane1)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 371, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(16, Short.MAX_VALUE))
        );

        txt_timkiem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txt_timkiemActionPerformed(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setText("Tìm Kiếm");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txt_timkiem, javax.swing.GroupLayout.PREFERRED_SIZE, 865, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txt_timkiem, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel1, javax.swing.GroupLayout.Alignment.TRAILING))))
                .addGap(18, 18, 18)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        javax.swing.GroupLayout pnlthongtinkhachhangLayout = new javax.swing.GroupLayout(pnlthongtinkhachhang);
        pnlthongtinkhachhang.setLayout(pnlthongtinkhachhangLayout);
        pnlthongtinkhachhangLayout.setHorizontalGroup(
            pnlthongtinkhachhangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, 944, Short.MAX_VALUE)
        );
        pnlthongtinkhachhangLayout.setVerticalGroup(
            pnlthongtinkhachhangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        Tabs.addTab("Dach sách địa chỉ nhận hàng", pnlthongtinkhachhang);

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204)));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setText("Tên người nhận :");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setText("Số điện thoại :");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setText("Tỉnh thành :");

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel6.setText("Phường/Xã :");

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel7.setText("Địa chỉ chi tiết :");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setText("Quận/Huyện :");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGap(10, 10, 10)
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel7)
                            .addComponent(jLabel3)
                            .addComponent(jLabel6)
                            .addComponent(jLabel5)
                            .addComponent(jLabel4))))
                .addGap(13, 13, 13)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txt_px)
                    .addComponent(txt_tennn, javax.swing.GroupLayout.DEFAULT_SIZE, 794, Short.MAX_VALUE)
                    .addComponent(txt_sdtnn)
                    .addComponent(txt_dcttnn)
                    .addComponent(txt_qh)
                    .addComponent(txt_tinh))
                .addContainerGap())
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txt_tennn, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 21, Short.MAX_VALUE)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txt_sdtnn, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3))
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txt_dcttnn, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7))
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txt_px, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6))
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txt_qh, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5))
                .addGap(32, 32, 32)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txt_tinh, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4))
                .addGap(29, 29, 29))
        );

        btn_them.setBackground(new java.awt.Color(255, 183, 77));
        btn_them.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_them.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/add-removebg-preview.png"))); // NOI18N
        btn_them.setText("Thêm");
        btn_them.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_themActionPerformed(evt);
            }
        });

        btn_capnhat.setBackground(new java.awt.Color(255, 183, 77));
        btn_capnhat.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_capnhat.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/tools.png"))); // NOI18N
        btn_capnhat.setText("Cập Nhật");
        btn_capnhat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_capnhatActionPerformed(evt);
            }
        });

        btn_lammoi.setBackground(new java.awt.Color(255, 183, 77));
        btn_lammoi.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_lammoi.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/load-removebg-preview (1).png"))); // NOI18N
        btn_lammoi.setText("Làm Mới");
        btn_lammoi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_lammoiActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(158, 158, 158)
                .addComponent(btn_them, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(141, 141, 141)
                .addComponent(btn_capnhat)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btn_lammoi)
                .addGap(123, 123, 123))
        );

        jPanel4Layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {btn_capnhat, btn_lammoi, btn_them});

        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(38, 38, 38)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_them, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_capnhat)
                    .addComponent(btn_lammoi))
                .addContainerGap(92, Short.MAX_VALUE))
        );

        jPanel4Layout.linkSize(javax.swing.SwingConstants.VERTICAL, new java.awt.Component[] {btn_capnhat, btn_lammoi, btn_them});

        javax.swing.GroupLayout pnlthietlapthongtinkhachhangLayout = new javax.swing.GroupLayout(pnlthietlapthongtinkhachhang);
        pnlthietlapthongtinkhachhang.setLayout(pnlthietlapthongtinkhachhangLayout);
        pnlthietlapthongtinkhachhangLayout.setHorizontalGroup(
            pnlthietlapthongtinkhachhangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlthietlapthongtinkhachhangLayout.setVerticalGroup(
            pnlthietlapthongtinkhachhangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        Tabs.addTab("Thiết Lập thông tin nhận hàng", pnlthietlapthongtinkhachhang);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(Tabs)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(Tabs)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txt_timkiemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txt_timkiemActionPerformed
        // TODO add your handling code here:

    }//GEN-LAST:event_txt_timkiemActionPerformed

    private void tbl_diachiphieunguoinhanMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tbl_diachiphieunguoinhanMouseClicked
        // TODO add your handling code here:
        if (evt.getClickCount() == 2) {
            Tabs.setSelectedIndex(1);
            this.edit();
        }


    }//GEN-LAST:event_tbl_diachiphieunguoinhanMouseClicked

    private void btn_themActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_themActionPerformed
        // TODO add your handling code here:
        this.create();
    }//GEN-LAST:event_btn_themActionPerformed

    private void btn_lammoiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_lammoiActionPerformed
        // TODO add your handling code here:
        clear();
    }//GEN-LAST:event_btn_lammoiActionPerformed

    private void btn_capnhatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_capnhatActionPerformed
        // TODO add your handling code here:
        this.update();
    }//GEN-LAST:event_btn_capnhatActionPerformed

    private void btn_chonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_chonActionPerformed
        // TODO add your handling code here:

        index = tbl_diachiphieunguoinhan.getSelectedRow();
        if (index != -1) {
            selectedDCPN = listdcnn.get(index);   // hoặc lấy từ model
            dcpnhduocchon = selectedDCPN; // gán vào biến để lấy về JFrame cha

            if (selectedDCPN != null) {
                panel.setfromDCPNH(selectedDCPN);
                this.dispose();
            } else {
                XDialog.alert("Vui lòng chọn 1 địa chỉ người nhận");
            }
        } else {
            XDialog.alert("Vui lòng chọn 1 địa chỉ người nhận");
        }
    }//GEN-LAST:event_btn_chonActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                banhangJPanel fakePanel = new banhangJPanel(); // tạo panel giả
                thongtindiachiphieunguoinhanJDialog dialog = new thongtindiachiphieunguoinhanJDialog(new javax.swing.JFrame(), true, fakePanel);
                dialog.setVisible(true);
            }
        });
    }

    public String maDCPNN() {
        String prefix = "DCPNN-";
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder();

        Random random = new Random();
        for (int i = 0; i < 6; i++) {
            int index1 = random.nextInt(chars.length());
            sb.append(chars.charAt(index1));
        }

        return prefix + sb.toString();
    }

    public static class NumericFilter extends DocumentFilter {

        @Override
        public void insertString(DocumentFilter.FilterBypass fb, int offset, String string, AttributeSet attr)
                throws BadLocationException {
            if (string != null) {
                string = string.replaceAll("[^0-9]", ""); // Loại bỏ ký tự không phải số
                super.insertString(fb, offset, string, attr);
            }
        }

        @Override
        public void replace(DocumentFilter.FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                throws BadLocationException {
            if (text != null) {
                text = text.replaceAll("[^0-9]", ""); // Loại bỏ ký tự không phải số
                super.replace(fb, offset, length, text, attrs);
            }
        }
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTabbedPane Tabs;
    private javax.swing.JButton btn_capnhat;
    private javax.swing.JButton btn_chon;
    private javax.swing.JButton btn_lammoi;
    private javax.swing.JButton btn_them;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JPanel pnlthietlapthongtinkhachhang;
    private javax.swing.JPanel pnlthongtinkhachhang;
    private javax.swing.JTable tbl_diachiphieunguoinhan;
    private javax.swing.JTextField txt_dcttnn;
    private javax.swing.JTextField txt_px;
    private javax.swing.JTextField txt_qh;
    private javax.swing.JTextField txt_sdtnn;
    private javax.swing.JTextField txt_tennn;
    private javax.swing.JTextField txt_timkiem;
    private javax.swing.JTextField txt_tinh;
    // End of variables declaration//GEN-END:variables
}
