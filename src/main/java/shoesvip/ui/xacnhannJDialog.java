/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package shoesvip.ui;

import java.awt.Dimension;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Date;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import shoesvip.dao.diachikhachhangDAO;
import shoesvip.dao.diachiphieunguoinhanDAO;
import shoesvip.dao.hoadonDAO;
import shoesvip.dao.impl.diachikhachhangDAOImpl;
import shoesvip.dao.impl.diachiphieunguoinhanDAOImpl;
import shoesvip.dao.impl.hoadonDAOImpl;
import shoesvip.dao.impl.khachhangDAOImpl;
import shoesvip.dao.impl.lichsuhoadonDAOImpl;
import shoesvip.dao.khachhangDAO;
import shoesvip.dao.lichsuhoadonDAO;
import shoesvip.entity.diachikhachhang;
import shoesvip.entity.diachiphieunguoinhan;
import shoesvip.entity.hoadon;
import shoesvip.entity.khachhang;
import shoesvip.entity.lichsuhoadon;
import shoesvip.util.XAuth;
import shoesvip.util.XDate;
import shoesvip.util.XDialog;

/**
 *
 * @author Gigabyte
 */
public class xacnhannJDialog extends javax.swing.JDialog {

    /**
     * Creates new form xacnhannJDialog
     */
    hoadonDAO hdDAO = new hoadonDAOImpl();
    khachhangDAO khDAO = new khachhangDAOImpl();
    diachikhachhangDAO dckhDAO = new diachikhachhangDAOImpl();
    diachiphieunguoinhanDAO dcpnnDAO = new diachiphieunguoinhanDAOImpl();
    public hoadon setselectHD;
    private hoadonJPanel panel;
    private DefaultTableModel moda2;
    private JPanel[] stepPanels;
    private JLabel[] iconlabels;
    private JLabel[] labels;
    private JLabel[] tglabels;
    int trangThaiIndex = 0;

    public xacnhannJDialog(java.awt.Frame parent, boolean modal, hoadonJPanel panel, hoadon hd) {
        super(parent, modal);
        initComponents();
        this.panel = panel;
        this.setselectHD = hd;

        tt();
        open();
    }

    public void setSelectHD(hoadon hd) {
        this.setselectHD = hd;
    }

    public String formatCurrency(BigDecimal value) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        DecimalFormat df = new DecimalFormat("#,###", symbols);
        df.setMaximumFractionDigits(0); // Không lấy phần thập phân
        df.setParseBigDecimal(true);
        return df.format(value) + " đ";
    }

    void setthongtinhd() {
        txt_mahd.setEditable(false);
        txt_nv.setEditable(false);
        txt_tongtienchgiam.setEditable(false);
        txt_sotiengiam.setEditable(false);
        txt_tongsaugiam.setEditable(false);
        txt_diachi.setEditable(false);
        txt_tenKH.setEditable(false);
        Integer idkh = setselectHD.getIdkhachhang();
        Integer dcpnn = setselectHD.getIddiachiphieunguoinhan();
        Integer iddc = null;
        khachhang kh = (idkh != null) ? khDAO.findById(idkh) : null;
        BigDecimal tongtiensaugiamok = setselectHD.getTongtienchuagiam().subtract(setselectHD.getSotiengiamgia());
        txt_mahd.setText(setselectHD.getMahoadon());
        txt_nv.setText(XAuth.user.getManhanvien());
        txt_tongtienchgiam.setText(formatCurrency(setselectHD.getTongtienchuagiam()));
        txt_sotiengiam.setText(formatCurrency(setselectHD.getSotiengiamgia()));
        txt_tongsaugiam.setText(formatCurrency(setselectHD.getTongtiensaugiam()));

        if (dcpnn == null) {
            if (kh != null) {
                iddc = kh.getIddiachi();
            }

            diachikhachhang dc = (iddc != null) ? dckhDAO.findById(iddc) : null;

            txt_tenKH.setText(kh != null ? kh.getHovaten() : "");
            txt_diachi.setText(dc != null ? dc.getTinhthanh() : "");

        } else {
            // Nếu có địa chỉ người nhận riêng
            diachiphieunguoinhan dp = dcpnnDAO.findById(dcpnn);

            String tenNguoiNhan = (dp != null) ? dp.getTenguoinhan() : "";
            String diaChiNhan = (dp != null)
                    ? String.join(", ",
                            dp.getDiachichitietnguoinhan(),
                            dp.getPhuongnguoinhan(),
                            dp.getHuyennguoinhan(),
                            dp.getTinhnguoinhan())
                    : "";
            txt_tenKH.setText(tenNguoiNhan);
            txt_diachi.setText(diaChiNhan);

        }
    }

    void open() {
        this.setLocationRelativeTo(null);
        initTrangThaiLabels();
        setthongtinhd();
    }

    int tt() {
        int tt = setselectHD.getTrangthai();
        System.out.println("Trạng thái hóa đơn: " + tt);
        if (tt == 6) {
            trangThaiIndex = 1;
        } else if (tt == 1) {
            trangThaiIndex = 1;
        } else if (tt == 7) {
            trangThaiIndex = 2;
        } else if (tt == 3) {
            trangThaiIndex = 3;
        } else if (tt == 4) {
            trangThaiIndex = 4;
        } else if (tt == 5) {
            trangThaiIndex = 5;
        } else {
            trangThaiIndex = 0;
        }

        return trangThaiIndex;
    }

    String[] trangThaiList = {
        "Chờ xác nhận",
        "Đã thanh toán",
        "Đã xác nhận",
        "Chờ giao hàng",
        "Đang giao hàng",
        "Giao hàng thành công"
    };

    private void initTrangThaiLabels() {
        labels = new JLabel[]{lblTrangthai1, lblTrangthai2, lblTrangthai3, lblTrangthai4, lblTrangthai5, lblTrangthai6};
        iconlabels = new JLabel[]{lblicon1, lblicon2, lblicon3, lblicon4, lblicon5, lblicon6};
        tglabels = new JLabel[]{lbl_tg1, lbl_tg2, lbl_tg3, lbl_tg4, lbl_tg5, lbl_tg6};

        Date ngayThem = setselectHD.getNgaythem();
        Date ngaySua = setselectHD.getNgaysua();

        for (int i = 0; i < labels.length; i++) {
            labels[i].setVisible(false);
            iconlabels[i].setVisible(false);
            tglabels[i].setVisible(false);
        }

        tt();

        for (int i = 0; i <= trangThaiIndex; i++) {
            labels[i].setVisible(true);
            labels[i].setText(trangThaiList[i]);
            iconlabels[i].setVisible(true);
            tglabels[i].setVisible(true);

            if (i == 0 || i == 1) {
                // Chờ xác nhận = ngày tạo
                tglabels[i].setText(XDate.format(ngayThem, XDate.PATTERN_SHORT_DAY));
            } else {
                // Các trạng thái sau dùng ngày sửa nếu có
                if (ngaySua != null) {
                    tglabels[i].setText(XDate.format(ngaySua, XDate.PATTERN_SHORT_DAY));
                } else {
                    tglabels[i].setText("Đang cập nhật...");
                }
            }
        }

        if (trangThaiIndex + 1 < trangThaiList.length) {
            btn_xacnhan.setText(trangThaiList[trangThaiIndex + 1]);
        } else {
            btn_xacnhan.setText(trangThaiList[trangThaiList.length - 1]);
            btn_xacnhan.setEnabled(false);
        }
        if (trangThaiIndex >= 3) {
            btn_huyHD.setEnabled(false);
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        txt_mahd = new javax.swing.JTextField();
        txt_tenKH = new javax.swing.JTextField();
        txt_diachi = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        txt_nv = new javax.swing.JTextField();
        txt_tongtienchgiam = new javax.swing.JTextField();
        txt_sotiengiam = new javax.swing.JTextField();
        txt_tongsaugiam = new javax.swing.JTextField();
        jPanel2 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        lblicon3 = new javax.swing.JLabel();
        lblTrangthai3 = new javax.swing.JLabel();
        lbl_tg3 = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        lblicon1 = new javax.swing.JLabel();
        lblTrangthai1 = new javax.swing.JLabel();
        lbl_tg1 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        lblicon2 = new javax.swing.JLabel();
        lblTrangthai2 = new javax.swing.JLabel();
        lbl_tg2 = new javax.swing.JLabel();
        jPanel8 = new javax.swing.JPanel();
        lblicon6 = new javax.swing.JLabel();
        lblTrangthai6 = new javax.swing.JLabel();
        lbl_tg6 = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        lblicon5 = new javax.swing.JLabel();
        lblTrangthai5 = new javax.swing.JLabel();
        lbl_tg5 = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        lblicon4 = new javax.swing.JLabel();
        lblTrangthai4 = new javax.swing.JLabel();
        lbl_tg4 = new javax.swing.JLabel();
        btn_huyHD = new javax.swing.JButton();
        btn_xacnhan = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setText("Thông tin hóa đơn : ");

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204), 2));

        jLabel2.setText("Mã hóa đơn : ");

        jLabel3.setText("Tên khách hàng :");

        jLabel4.setText("Địa chỉ :");

        jLabel6.setText("Tổng tiền chưa giảm :");

        jLabel7.setText("Số tiền giảm :");

        jLabel9.setText("Tổng tiền sau giảm :");

        jLabel10.setText("Mã NV : ");

        txt_tongtienchgiam.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txt_tongtienchgiamActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(33, 33, 33)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2)
                    .addComponent(jLabel3)
                    .addComponent(jLabel4)
                    .addComponent(jLabel10))
                .addGap(29, 29, 29)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txt_nv, javax.swing.GroupLayout.DEFAULT_SIZE, 351, Short.MAX_VALUE)
                    .addComponent(txt_tenKH)
                    .addComponent(txt_diachi)
                    .addComponent(txt_mahd))
                .addGap(190, 190, 190)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel6)
                        .addGap(18, 18, 18)
                        .addComponent(txt_tongtienchgiam, javax.swing.GroupLayout.DEFAULT_SIZE, 351, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel7)
                        .addGap(62, 62, 62)
                        .addComponent(txt_sotiengiam))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel9)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 26, Short.MAX_VALUE)
                        .addComponent(txt_tongsaugiam, javax.swing.GroupLayout.PREFERRED_SIZE, 351, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(86, 86, 86))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txt_mahd, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6)
                    .addComponent(txt_tongtienchgiam, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(34, 34, 34)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(jLabel10)
                    .addComponent(txt_nv, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txt_sotiengiam, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(42, 42, 42)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txt_tenKH, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(txt_tongsaugiam, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel9))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 31, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txt_diachi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4))
                .addGap(20, 20, 20))
        );

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));

        lblicon3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblicon3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/check.png"))); // NOI18N

        lblTrangthai3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTrangthai3.setText("jLabel6");

        lbl_tg3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_tg3.setText("jLabel7");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblicon3, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbl_tg3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblTrangthai3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblicon3, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 53, Short.MAX_VALUE)
                .addComponent(lblTrangthai3)
                .addGap(42, 42, 42)
                .addComponent(lbl_tg3)
                .addContainerGap())
        );

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));
        jPanel5.setPreferredSize(new java.awt.Dimension(166, 258));

        lblicon1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblicon1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/waiting.png"))); // NOI18N

        lblTrangthai1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTrangthai1.setText("jLabel6");

        lbl_tg1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_tg1.setText("jLabel7");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblTrangthai1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblicon1, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lbl_tg1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addComponent(lblicon1, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(54, 54, 54)
                .addComponent(lblTrangthai1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 41, Short.MAX_VALUE)
                .addComponent(lbl_tg1)
                .addContainerGap())
        );

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));
        jPanel7.setPreferredSize(new java.awt.Dimension(166, 258));

        lblicon2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblicon2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/pay (1).png"))); // NOI18N

        lblTrangthai2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTrangthai2.setText("jLabel6");

        lbl_tg2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_tg2.setText("jLabel7");

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblTrangthai2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblicon2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
            .addComponent(lbl_tg2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addComponent(lblicon2, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(54, 54, 54)
                .addComponent(lblTrangthai2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lbl_tg2)
                .addContainerGap())
        );

        jPanel8.setBackground(new java.awt.Color(255, 255, 255));
        jPanel8.setPreferredSize(new java.awt.Dimension(166, 258));

        lblicon6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblicon6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/delivery-man.png"))); // NOI18N

        lblTrangthai6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTrangthai6.setText("jLabel6");

        lbl_tg6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_tg6.setText("jLabel7");

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblTrangthai6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblicon6, javax.swing.GroupLayout.DEFAULT_SIZE, 195, Short.MAX_VALUE))
            .addComponent(lbl_tg6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addComponent(lblicon6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblTrangthai6)
                .addGap(42, 42, 42)
                .addComponent(lbl_tg6)
                .addContainerGap())
        );

        jPanel10.setBackground(new java.awt.Color(255, 255, 255));
        jPanel10.setPreferredSize(new java.awt.Dimension(166, 258));

        lblicon5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblicon5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/delivery-bike.png"))); // NOI18N

        lblTrangthai5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTrangthai5.setText("jLabel6");

        lbl_tg5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_tg5.setText("jLabel7");

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblTrangthai5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblicon5, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
            .addComponent(lbl_tg5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addComponent(lblicon5, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblTrangthai5)
                .addGap(43, 43, 43)
                .addComponent(lbl_tg5)
                .addContainerGap())
        );

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setPreferredSize(new java.awt.Dimension(166, 258));

        lblicon4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblicon4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/delivery-boy.png"))); // NOI18N

        lblTrangthai4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTrangthai4.setText("jLabel6");

        lbl_tg4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_tg4.setText("jLabel7");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblTrangthai4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblicon4, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
            .addComponent(lbl_tg4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addComponent(lblicon4, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblTrangthai4)
                .addGap(42, 42, 42)
                .addComponent(lbl_tg4)
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, 201, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(92, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(78, 78, 78)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jPanel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jPanel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap(39, Short.MAX_VALUE))
        );

        btn_huyHD.setBackground(new java.awt.Color(255, 183, 77));
        btn_huyHD.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_huyHD.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/cancel (1).png"))); // NOI18N
        btn_huyHD.setText("Hủy HD");
        btn_huyHD.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_huyHDActionPerformed(evt);
            }
        });

        btn_xacnhan.setBackground(new java.awt.Color(255, 183, 77));
        btn_xacnhan.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_xacnhan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/booking (1).png"))); // NOI18N
        btn_xacnhan.setText("hhh");
        btn_xacnhan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_xacnhanActionPerformed(evt);
            }
        });

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setText("Trạng Thái :");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(89, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(955, 955, 955)
                        .addComponent(btn_huyHD)
                        .addGap(41, 41, 41)
                        .addComponent(btn_xacnhan))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(34, 34, 34)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel1)
                            .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(6, 6, 6))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 25, Short.MAX_VALUE)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(118, 118, 118))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btn_xacnhan)
                            .addComponent(btn_huyHD))
                        .addGap(54, 54, 54))))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents
    lichsuhoadonDAO lshdDAO = new lichsuhoadonDAOImpl();
    List<lichsuhoadon> listlshd = List.of();
    String manv = XAuth.user.getManhanvien();

    void hanhdong(String tt) {
        Integer t = setselectHD.getIdhoadon();
        if (t == -1) {
            lichsuhoadon ls = new lichsuhoadon(manv, XDate.now(), tt);
            lshdDAO.create(ls);
        } else {
            lichsuhoadon ls = new lichsuhoadon(t, manv, XDate.now(), tt);
            lshdDAO.create(ls);

        }

    }

    public void filltoalllsdh(List<lichsuhoadon> c) {
        moda2.setRowCount(0);

        int stt = 0;

        c = lshdDAO.ssngay(setselectHD.getIdhoadon());
        for (lichsuhoadon x : c) {
            String t1 = XDate.format(x.getNgaytao(), XDate.PATTERN_FULL);
            moda2.addRow(new Object[]{++stt, x.getNguoithem(), t1, x.getMotahoatdong()});
        }

    }

    private void btn_xacnhanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_xacnhanActionPerformed
        // TODO add your handling code here:

        Date now = null;
        tt();
        if (trangThaiIndex + 1 < trangThaiList.length) {
            trangThaiIndex++; // Sang bước mới
            labels[trangThaiIndex].setVisible(true);
            labels[trangThaiIndex].setText(trangThaiList[trangThaiIndex]);
            iconlabels[trangThaiIndex].setVisible(true);
            tglabels[trangThaiIndex].setVisible(true);
            if (this.setselectHD.getTrangthai() == 6) {
                setselectHD.setTrangthai(7);
                now = XDate.now();
                setselectHD.setNgaysua(now);
                lbl_tg3.setText(XDate.format(now, XDate.PATTERN_SHORT_DAY));
                setselectHD.setNguoisua(XAuth.user.getManhanvien());
                hdDAO.update(setselectHD);

            } else if (this.setselectHD.getTrangthai() == 7) {
                setselectHD.setTrangthai(3);
                now = XDate.now();
                setselectHD.setNgaysua(now);
                lbl_tg4.setText(XDate.format(now, XDate.PATTERN_SHORT_DAY));
                setselectHD.setNguoisua(XAuth.user.getManhanvien());
                hdDAO.update(setselectHD);
                hanhdong("Chờ giao hàng");
            } else if (this.setselectHD.getTrangthai() == 3) {

                setselectHD.setTrangthai(4);
                now = XDate.now();
                setselectHD.setNgaysua(now);
                lbl_tg5.setText(XDate.format(now, XDate.PATTERN_SHORT_DAY));
                setselectHD.setNguoisua(XAuth.user.getManhanvien());
                hdDAO.update(setselectHD);
                hanhdong("Đang giao hàng");

            } else if (this.setselectHD.getTrangthai() == 4) {
                setselectHD.setTrangthai(5);
                now = XDate.now();
                setselectHD.setNgaysua(now);
                lbl_tg6.setText(XDate.format(now, XDate.PATTERN_SHORT_DAY));
                setselectHD.setNguoisua(XAuth.user.getManhanvien());
                hdDAO.update(setselectHD);
                hanhdong("Giao hàng thành công");
            }

            // Đổi text nút sang bước tiếp theo (nếu có)
            if (trangThaiIndex + 1 < trangThaiList.length) {
                btn_xacnhan.setText(trangThaiList[trangThaiIndex + 1]);
            } else {
                btn_xacnhan.setEnabled(false); // Không còn bước nào → disable
            }
            if (trangThaiIndex >= 3) {
                btn_huyHD.setEnabled(false);
            }
        }
        panel.reloadLichSuHoaDon(setselectHD.getIdhoadon());
    }//GEN-LAST:event_btn_xacnhanActionPerformed

    private void btn_huyHDActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_huyHDActionPerformed
        // TODO add your handling code here:

        if (XDialog.confirm("Bạn có muốn hủy hóa đơn không?")) {
            this.setselectHD.setTrangthai(2);
            hdDAO.update(setselectHD);
            hanhdong("Hủy hóa đơn");
            panel.reloadLichSuHoaDon(setselectHD.getIdhoadon());

        }


    }//GEN-LAST:event_btn_huyHDActionPerformed

    private void txt_tongtienchgiamActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txt_tongtienchgiamActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txt_tongtienchgiamActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(xacnhannJDialog.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(xacnhannJDialog.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(xacnhannJDialog.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(xacnhannJDialog.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                hoadon fakeHD = new hoadon();
                hoadonJPanel fakePanel = new hoadonJPanel(null); // tạo panel giả
                xacnhannJDialog dialog = new xacnhannJDialog(new javax.swing.JFrame(), true, fakePanel, fakeHD);
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_huyHD;
    private javax.swing.JButton btn_xacnhan;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JLabel lblTrangthai1;
    private javax.swing.JLabel lblTrangthai2;
    private javax.swing.JLabel lblTrangthai3;
    private javax.swing.JLabel lblTrangthai4;
    private javax.swing.JLabel lblTrangthai5;
    private javax.swing.JLabel lblTrangthai6;
    private javax.swing.JLabel lbl_tg1;
    private javax.swing.JLabel lbl_tg2;
    private javax.swing.JLabel lbl_tg3;
    private javax.swing.JLabel lbl_tg4;
    private javax.swing.JLabel lbl_tg5;
    private javax.swing.JLabel lbl_tg6;
    private javax.swing.JLabel lblicon1;
    private javax.swing.JLabel lblicon2;
    private javax.swing.JLabel lblicon3;
    private javax.swing.JLabel lblicon4;
    private javax.swing.JLabel lblicon5;
    private javax.swing.JLabel lblicon6;
    private javax.swing.JTextField txt_diachi;
    private javax.swing.JTextField txt_mahd;
    private javax.swing.JTextField txt_nv;
    private javax.swing.JTextField txt_sotiengiam;
    private javax.swing.JTextField txt_tenKH;
    private javax.swing.JTextField txt_tongsaugiam;
    private javax.swing.JTextField txt_tongtienchgiam;
    // End of variables declaration//GEN-END:variables
}
