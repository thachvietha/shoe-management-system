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
import shoesvip.dao.impl.diachikhachhangDAOImpl;
import shoesvip.dao.impl.khachhangDAOImpl;
import shoesvip.dao.impl.nhanvienDAOImpl;
import shoesvip.dao.khachhangDAO;
import shoesvip.dao.nhanvienDAO;
import shoesvip.entity.diachikhachhang;
import shoesvip.entity.khachhang;
import shoesvip.entity.nhanvien;
import shoesvip.util.XDate;
import shoesvip.util.XDialog;

/**
 *
 * @author Admin
 */
public class thongtinkhachhangDHJDialog extends javax.swing.JDialog {

    private DefaultTableModel mol = new DefaultTableModel();
    private int index = -1;
    List<khachhang> lstkhachhangs = List.of();
    khachhangDAO KHCN = new khachhangDAOImpl();
    List<diachikhachhang> lstdiachis = List.of();
    diachikhachhangDAO DCKH = new diachikhachhangDAOImpl();
    public khachhang setselectKH;
    private banhangJPanel panel;

    /**
     * Creates new form thongtinkhachhangJDialog
     */
    private khachhang khachhangDuocChon = null;

    public khachhang getKhachhangDuocChon() {
        return khachhangDuocChon;
    }

    public thongtinkhachhangDHJDialog(java.awt.Frame parent, boolean modal, banhangJPanel panel) {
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
                String SDT = txt_timkiem.getText().trim();
                fillTableBySDT(SDT);
            }
        });
        // Gắn filter vào trường nhập số
        PlainDocument doc = (PlainDocument) txt_timkiem.getDocument();
        doc.setDocumentFilter(new NumericFilter());

    }

    public void fillTable() {
        mol = (DefaultTableModel) tbl_danhsachkhachhang.getModel();
        mol.setRowCount(0);
        lstkhachhangs = KHCN.findAll();
        int stt = 0;

        for (khachhang kh : lstkhachhangs) {
            stt++;
            String diaChi = "";
            Date ngaySinh = kh.getNgaysinh() == null ? null : kh.getNgaysinh();
            String gioitinh = kh.getGioitinh() == null ? "" : (kh.getGioitinh() ? "Nam" : "Nữ");
            String sdt = kh.getSodienthoai() != null ? kh.getSodienthoai() : "";
            String email = kh.getEmail() != null ? kh.getEmail() : "";

            if (kh.getIddiachi() != null) {
                diachikhachhang dc = DCKH.findById(kh.getIddiachi());
                if (dc != null) {
                    String diaChiCuThe = dc.getDiachicuthe() != null ? dc.getDiachicuthe() : "";
                    String phuongxa = dc.getPhuongxa() != null ? dc.getPhuongxa() : "";
                    String quanhuyen = dc.getQuanhuyen() != null && !dc.getQuanhuyen().isEmpty() ? ", " + dc.getQuanhuyen() : "";
                    String tinhthanh = dc.getTinhthanh() != null ? ", " + dc.getTinhthanh() : "";

                    diaChi = diaChiCuThe + ", " + phuongxa + quanhuyen + tinhthanh;
                }
            }

            Object[] toDataRow = new Object[]{
                stt,
                kh.getHovaten() != null ? kh.getHovaten() : "",
                ngaySinh != null ? XDate.format(ngaySinh, XDate.PATTERN_SHORT_DAY) : "",
                gioitinh,
                sdt,
                email,
                diaChi
            };
            mol.addRow(toDataRow);
        }
    }

    public void fillTableBySDT(String SDT) {
        mol = (DefaultTableModel) tbl_danhsachkhachhang.getModel();
        mol.setRowCount(0);
        lstkhachhangs = KHCN.timTheoSDT(SDT);
        int stt = 0;

        for (khachhang kh : lstkhachhangs) {
            stt++;
            String diaChi = "";
            Date ngaySinh = kh.getNgaysinh() == null ? null : kh.getNgaysinh();
            String gioitinh = kh.getGioitinh() == null ? "" : (kh.getGioitinh() ? "Nam" : "Nữ");
            String sdt = kh.getSodienthoai() != null ? kh.getSodienthoai() : "";
            String email = kh.getEmail() != null ? kh.getEmail() : "";

            if (kh.getIddiachi() != null) {
                diachikhachhang dc = DCKH.findById(kh.getIddiachi());
                if (dc != null) {
                    String diaChiCuThe = dc.getDiachicuthe() != null ? dc.getDiachicuthe() : "";
                    String phuongxa = dc.getPhuongxa() != null ? dc.getPhuongxa() : "";
                    String quanhuyen = dc.getQuanhuyen() != null && !dc.getQuanhuyen().isEmpty() ? ", " + dc.getQuanhuyen() : "";
                    String tinhthanh = dc.getTinhthanh() != null ? ", " + dc.getTinhthanh() : "";

                    diaChi = diaChiCuThe + ", " + phuongxa + quanhuyen + tinhthanh;
                }
            }

            Object[] toDataRow = new Object[]{
                stt,
                kh.getHovaten() != null ? kh.getHovaten() : "",
                ngaySinh != null ? XDate.format(ngaySinh, XDate.PATTERN_SHORT_DAY) : "",
                gioitinh,
                sdt,
                email,
                diaChi
            };
            mol.addRow(toDataRow);
        }
    }

    public void setform(khachhang entity) {
        txt_tenkhachhang.setText(entity.getHovaten());
        if (entity.getNgaysinh() == null) {
            txt_ngaysinh.setText("");
        } else {
            txt_ngaysinh.setText(XDate.format(entity.getNgaysinh()));
        }

        txt_sodienthoai.setText(entity.getSodienthoai());
        if (entity.getGioitinh() == null) {
            rdo_nam.setSelected(false);
            rdo_nu.setSelected(false);

        } else if (entity.getGioitinh() == false) {
            rdo_nu.setSelected(true);
        } else {
            rdo_nam.setSelected(true);
        }
        txt_email.setText(entity.getEmail());
        txt_diachi.setText(tbl_danhsachkhachhang.getValueAt(index, 6).toString());
    }

    public khachhang getform() {
        if (txt_tenkhachhang.getText().trim().isEmpty()) {
            XDialog.alert("Tên khách hàng không được để trống");
            return null;

        }
        if (txt_ngaysinh.getText().trim().isEmpty()) {
            XDialog.alert("Ngày Sinh không được để trống");
            return null;
        }
//        if (txt_sodienthoai.getText().trim().isEmpty()) {
//            XDialog.alert("Số điện thoại không được để trống");
//            return null;
//        }

        khachhang k = new khachhang();
        k.setHovaten(txt_tenkhachhang.getText().trim());
        k.setSodienthoai(txt_sodienthoai.getText().trim());
        k.setEmail(txt_email.getText().trim());
        if (rdo_nam.isSelected()) {
            k.setGioitinh(true);
        } else {
            k.setGioitinh(false);
        }
        return k;
    }

    public void edit() {
        index = tbl_danhsachkhachhang.getSelectedRow();

        khachhang k = lstkhachhangs.get(index);
        if (k == null) {
            return;
        }
        this.setform(k);
        Tabs.setSelectedIndex(1);
    }

    public void create() {
        if (!XDialog.confirm("Bạn có muốn thêm không")) {
            return;
        }
        khachhang k = this.getform();
        if (k == null) {
            return;
        }

        if (txt_email.getText().trim().isEmpty() && txt_sodienthoai.getText().trim().isEmpty()) {
            XDialog.alert("Vui lòng nhập một trong hai ô nhập(Số điện thoại-Email)");
        }
//            biểu thức chính quy
        String regex = "^[\\p{L}\\s]+$";
        if (!k.getHovaten().matches(regex)) {
            XDialog.alert("Tên sản phẩm phải là chữ và không có kí tự đặc biệt");
            return;
        }
        String regexsdt = "^(0[3|5|7|8|9])[0-9]{8}$";
        if (!txt_sodienthoai.getText().trim().isEmpty() && !txt_sodienthoai.getText().trim().matches(regexsdt)) {
            XDialog.alert("Vui lòng nhập đúng định dạng SĐT");
            return;
        }
        String regexemail = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
        if (!txt_email.getText().trim().isEmpty() && !txt_email.getText().trim().matches(regexemail)) {
            XDialog.alert("Vui lòng nhập đúng định dạng Email");
            return;
        }
        String regexdc = "^[^,]+,[^,]+,(?:[^,]+,)?[^,]+$";
        if (!txt_diachi.getText().trim().matches(regexdc)) {
            XDialog.alert("Vui lòng nhập đúng định dạng(các địa chỉ từ số nhà đến Thành Phố phân tách bởi dấu ,)");
            return;
        }
        k.setMakhachhang(this.maKH());
        // check trùng
        for (khachhang kh : lstkhachhangs) {
            if (txt_sodienthoai.getText().trim().equalsIgnoreCase(kh.getSodienthoai())) {
                XDialog.alert("Trùng Số Điện Thoại");
                return;
            }
            if (txt_email.getText().trim().equalsIgnoreCase(kh.getEmail())) {
                XDialog.alert("Trùng Email");
                return;
            }
            if (kh.getMakhachhang().equalsIgnoreCase(k.getMakhachhang())) {
                XDialog.alert("Trùng mã khách hàng");
                return;
            }
        }

        String inputdiachi = txt_diachi.getText().trim(); // "123 Lý Thường Kiệt,Phường 1,Quận 10,TP.HCM"
        String[] parts = inputdiachi.split(",", -1);
        if (parts.length < 3 || parts.length > 4) {
            XDialog.alert("Địa chỉ không hợp lệ");
            return;
        }

        diachikhachhang diaChi = DCKH.findByDCCT(txt_diachi.getText().trim());
        int idDiaChi;
        if (diaChi != null) {
            idDiaChi = diaChi.getIddiachi();
        } else {
            String cuthe = parts[0].trim();
            String phuongxa = parts[1].trim();
            String quanhuyen = (parts.length == 4) ? parts[2].trim() : null;
            String tinhthanh = (parts.length == 4) ? parts[3].trim() : parts[2].trim();
//            String ma = this.maDCKH();
            Date ngaythem = XDate.toTimestamp(XDate.now());
            String madckh = this.maDCKH();
            for (diachikhachhang kh : lstdiachis) {
                if (kh.getMadiachikhachhang().equalsIgnoreCase(madckh)) {
                    XDialog.alert("Trùng mã địa chỉ khách hàng");
                    return;
                }
            }
            diachikhachhang dc = new diachikhachhang(madckh, cuthe, phuongxa, quanhuyen, tinhthanh, null, ngaythem, true);
            DCKH.create(dc);
            idDiaChi = DCKH.findByDCCT(inputdiachi).getIddiachi();
        }
        String inputngaysinh = txt_ngaysinh.getText().trim();
        if (!inputngaysinh.trim().matches("\\d{2}-\\d{2}-\\d{4}")) {
            XDialog.alert("Vui lòng nhập ngày sinh đúng định dạng: dd-MM-yyyy");
            return;
        }

//          System.out.println("ns"+inputngaysinh);
        Date ngaySinh = XDate.parse(inputngaysinh, XDate.PATTERN_SHORT_DAY);
        String todayStr = XDate.format(XDate.now(), XDate.PATTERN_SHORT_DAY);
        Date todayOnly = XDate.parse(todayStr, XDate.PATTERN_SHORT_DAY);
        if (todayOnly.compareTo(ngaySinh) <= 0) {
            XDialog.alert("Ngày sinh không được lớn hơn ngày hiện tại");
            return;
        }
        if (todayOnly.getYear() - ngaySinh.getYear() > 100) {
            XDialog.alert("Ngày sinh không được lớn quá");
            return;
        }
        k.setNgaysinh(ngaySinh);
        k.setIddiachi(idDiaChi);

        k.setNgaythem(XDate.toTimestamp(XDate.now()));
        KHCN.create1(k);
        XDialog.alert("Thêm Thành Công");
        Tabs.setSelectedIndex(0);
        this.fillTable();
        clear();
    }

    public khachhang getformU() {
//        if (txt_sodienthoai.getText().trim().isEmpty()) {
//            XDialog.alert("Số điện thoại không được để trống");
//            return null;
//        }
        if (txt_ngaysinh.getText().trim().isEmpty()) {
            XDialog.alert("Ngày Sinh không được để trống");
            return null;
        }
        if (txt_tenkhachhang.getText().trim().isEmpty()) {
            XDialog.alert("Tên khách hàng không được để trống");
            return null;
        }
        index = tbl_danhsachkhachhang.getSelectedRow();
        if (index < 0) {
            XDialog.alert("Chưa chọn dòng nào");
            return null;
        }
        khachhang k = new khachhang();
        k.setHovaten(txt_tenkhachhang.getText().trim());
        String Sodienthoai = txt_sodienthoai.getText().trim();
        k.setSodienthoai(Sodienthoai);
        int idKH = lstkhachhangs.get(index).getIdkhachhang();
        k.setIdkhachhang(idKH);
        String email = txt_email.getText().trim();
        k.setEmail(email);
        boolean gt;
        if (rdo_nam.isSelected()) {
            gt = true;
        } else {
            gt = false;
        }
        k.setGioitinh(gt);
        Date ngaysua = XDate.toTimestamp(XDate.now());
        k.setNgaysua(ngaysua);

        return k;
    }

    public void update() {
        if (!XDialog.confirm("Bạn có muốn Sửa không")) {
            return;
        }
        index = tbl_danhsachkhachhang.getSelectedRow();
        khachhang k = this.getformU();
        if (k == null) {
            return;
        }
        String inputngaysinh = txt_ngaysinh.getText().trim();
        if (!inputngaysinh.trim().matches("\\d{2}-\\d{2}-\\d{4}")) {
            XDialog.alert("Vui lòng nhập ngày sinh đúng định dạng: dd-MM-yyyy");
            return;
        }

        Date ngaySinh = XDate.parse(inputngaysinh, XDate.PATTERN_SHORT_DAY);
        String todayStr = XDate.format(XDate.now(), XDate.PATTERN_SHORT_DAY);
        System.out.println("ngày hiện tại " + todayStr);
        Date todayOnly = XDate.parse(todayStr, XDate.PATTERN_SHORT_DAY);
        if (todayOnly.compareTo(ngaySinh) <= 0) {
            XDialog.alert("Ngày sinh không được lớn hơn hoặc bằng ngày hiện tại");
            return;
        }
        if (todayOnly.getYear() - ngaySinh.getYear() > 100) {
            XDialog.alert("Ngày sinh không được quá lớn");
            return;
        }
        k.setNgaysinh(ngaySinh);

        if (txt_email.getText().trim().isEmpty() && txt_sodienthoai.getText().trim().isEmpty()) {
            XDialog.alert("Vui lòng nhập một trong hai ô nhập(Số điện thoại-Email)");
        }
//            biểu thức chính quy
        String regex = "^[\\p{L}\\s]+$";
        if (!k.getHovaten().matches(regex)) {
            XDialog.alert("Tên sản phẩm phải là chữ và không có kí tự đặc biệt");
            return;
        }
        String regexsdt = "^(0[3|5|7|8|9])[0-9]{8}$";
        if (!txt_sodienthoai.getText().trim().isEmpty() && !txt_sodienthoai.getText().trim().matches(regexsdt)) {
            XDialog.alert("Vui lòng nhập đúng định dạng SĐT");
            return;
        }
        String regexemail = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
        if (!txt_email.getText().trim().isEmpty() && !txt_email.getText().trim().matches(regexemail)) {
            XDialog.alert("Vui lòng nhập đúng định dạng Email");
            return;
        }
        String input = txt_diachi.getText().trim(); // "123 Lý Thường Kiệt,Phường 1,Quận 10,TP.HCM"
        String[] parts = input.split(",", -1);
        if (parts.length < 3 || parts.length > 4) {
            XDialog.alert("Địa chỉ không hợp lệ");
            return;
        }
        if (index < 0 || index >= lstkhachhangs.size()) {
            XDialog.alert("Chưa chọn khách hàng để cập nhật");
            return;
        }
        int id = lstkhachhangs.get(index).getIdkhachhang();
        String sdt = txt_sodienthoai.getText().trim();
        for (khachhang kh : lstkhachhangs) {
            if (sdt.equalsIgnoreCase(kh.getSodienthoai().trim()) && kh.getIdkhachhang() != id) {
                XDialog.alert("Trùng số điện thoại");
                return;
            }
        }
        for (khachhang kh1 : lstkhachhangs) {
            if (txt_email.getText().trim().equalsIgnoreCase(kh1.getEmail()) && kh1.getIdkhachhang() != id) {
                XDialog.alert("Trùng Email");
                return;
            }
        }
        String cuthe = parts[0].trim();
        String phuongxa = parts[1].trim();
        String quanhuyen = (parts.length == 4) ? parts[2].trim() : null;
        String tinhthanh = (parts.length == 4) ? parts[3].trim() : parts[2].trim();
        diachikhachhang diaChi = DCKH.findByDCCT(txt_diachi.getText().trim());
        int idDiaChi;
        if (diaChi != null) {
            int countIDKH = KHCN.countKhachHangUsingDiaChi(diaChi.getIddiachi());
            if (countIDKH > 1) {
                String ma = this.maDCKH();
                Date ngaythem = XDate.toTimestamp(XDate.now());
                String madckh = this.maDCKH();
                for (diachikhachhang kh : lstdiachis) {
                    if (kh.getMadiachikhachhang().equalsIgnoreCase(madckh)) {
                        XDialog.alert("Trùng mã địa chỉ khách hàng");
                        return;
                    }
                }
                diachikhachhang dc = new diachikhachhang(madckh, cuthe, phuongxa, quanhuyen, tinhthanh, null, ngaythem, true);
                DCKH.create(dc);
                idDiaChi = DCKH.findByDCCT(txt_diachi.getText().trim()).getIddiachi();
                k.setIddiachi(idDiaChi);
                k.setNguoisua(null);
                KHCN.update1(k);
                XDialog.alert("Cập Nhật Thành Công");
                Tabs.setSelectedIndex(0);
                this.fillTable();

            } else {
                idDiaChi = diaChi.getIddiachi();
                Date ngaysua = XDate.toTimestamp(XDate.now());
                diachikhachhang dc = new diachikhachhang(idDiaChi, cuthe, phuongxa, quanhuyen, tinhthanh, null, ngaysua);
                DCKH.update(dc);

                k.setIddiachi(idDiaChi);

                k.setNguoisua(null);
                KHCN.update1(k);
                XDialog.alert("Cập Nhật Thành Công");
                Tabs.setSelectedIndex(0);
                this.fillTable();
            }
        } else {

            String ma = this.maDCKH();
            Date ngaythem = XDate.toTimestamp(XDate.now());
            String madckh = this.maDCKH();
            for (diachikhachhang kh : lstdiachis) {
                if (kh.getMadiachikhachhang().equalsIgnoreCase(madckh)) {
                    XDialog.alert("Trùng mã địa chỉ khách hàng");
                    return;
                }
            }
            diachikhachhang dc = new diachikhachhang(madckh, cuthe, phuongxa, quanhuyen, tinhthanh, null, ngaythem, true);
            DCKH.create(dc);
            idDiaChi = DCKH.findByDCCT(txt_diachi.getText().trim()).getIddiachi();
            k.setIddiachi(idDiaChi);
            k.setNguoisua(null);
            KHCN.update1(k);
            XDialog.alert("Cập Nhật Thành Công");
            Tabs.setSelectedIndex(0);
            this.fillTable();

        }
        clear();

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
        tbl_danhsachkhachhang = new javax.swing.JTable();
        jPanel5 = new javax.swing.JPanel();
        btn_chon = new javax.swing.JButton();
        txt_timkiem = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        pnlthietlapthongtinkhachhang = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        txt_tenkhachhang = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txt_sodienthoai = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        rdo_nam = new javax.swing.JRadioButton();
        rdo_nu = new javax.swing.JRadioButton();
        jLabel6 = new javax.swing.JLabel();
        txt_email = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        txt_ngaysinh = new javax.swing.JTextField();
        jScrollPane2 = new javax.swing.JScrollPane();
        txt_diachi = new javax.swing.JTextArea();
        jLabel5 = new javax.swing.JLabel();
        jPanel8 = new javax.swing.JPanel();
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

        tbl_danhsachkhachhang.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "STT", "Tên Khách Hàng", "Ngày Sinh", "Giới Tính", "Số Điện Thoại", "Email", "Địa Chỉ"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tbl_danhsachkhachhang.setRowHeight(40);
        tbl_danhsachkhachhang.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tbl_danhsachkhachhangMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tbl_danhsachkhachhang);
        if (tbl_danhsachkhachhang.getColumnModel().getColumnCount() > 0) {
            tbl_danhsachkhachhang.getColumnModel().getColumn(0).setMinWidth(50);
            tbl_danhsachkhachhang.getColumnModel().getColumn(0).setPreferredWidth(50);
            tbl_danhsachkhachhang.getColumnModel().getColumn(0).setMaxWidth(50);
            tbl_danhsachkhachhang.getColumnModel().getColumn(1).setMinWidth(150);
            tbl_danhsachkhachhang.getColumnModel().getColumn(1).setPreferredWidth(150);
            tbl_danhsachkhachhang.getColumnModel().getColumn(1).setMaxWidth(150);
            tbl_danhsachkhachhang.getColumnModel().getColumn(3).setMinWidth(80);
            tbl_danhsachkhachhang.getColumnModel().getColumn(3).setPreferredWidth(80);
            tbl_danhsachkhachhang.getColumnModel().getColumn(3).setMaxWidth(80);
            tbl_danhsachkhachhang.getColumnModel().getColumn(4).setMinWidth(100);
            tbl_danhsachkhachhang.getColumnModel().getColumn(4).setPreferredWidth(100);
            tbl_danhsachkhachhang.getColumnModel().getColumn(4).setMaxWidth(100);
            tbl_danhsachkhachhang.getColumnModel().getColumn(5).setMinWidth(150);
            tbl_danhsachkhachhang.getColumnModel().getColumn(5).setPreferredWidth(150);
            tbl_danhsachkhachhang.getColumnModel().getColumn(5).setMaxWidth(150);
            tbl_danhsachkhachhang.getColumnModel().getColumn(6).setMinWidth(300);
            tbl_danhsachkhachhang.getColumnModel().getColumn(6).setPreferredWidth(300);
            tbl_danhsachkhachhang.getColumnModel().getColumn(6).setMaxWidth(300);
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
                        .addGap(0, 6, Short.MAX_VALUE))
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

        Tabs.addTab("Danh Sách Khách Hàng", pnlthongtinkhachhang);

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204)));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setText("Tên Khách Hàng:");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setText("Số Điện Thoại:");

        txt_sodienthoai.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txt_sodienthoaiActionPerformed(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setText("Giới Tính:");

        rdo_nam.setBackground(new java.awt.Color(255, 255, 255));
        buttonGroup1.add(rdo_nam);
        rdo_nam.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        rdo_nam.setText("Nam");

        rdo_nu.setBackground(new java.awt.Color(255, 255, 255));
        buttonGroup1.add(rdo_nu);
        rdo_nu.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        rdo_nu.setText("Nữ");

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel6.setText("Email:");

        txt_email.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txt_emailActionPerformed(evt);
            }
        });

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel7.setText("Ngày Sinh:");

        txt_ngaysinh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txt_ngaysinhActionPerformed(evt);
            }
        });

        txt_diachi.setColumns(20);
        txt_diachi.setRows(5);
        txt_diachi.setBorder(null);
        jScrollPane2.setViewportView(txt_diachi);

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setText("Địa Chỉ:");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7)
                    .addComponent(jLabel4)
                    .addComponent(jLabel3)
                    .addComponent(jLabel6)
                    .addComponent(jLabel5))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txt_ngaysinh)
                    .addComponent(txt_tenkhachhang)
                    .addComponent(txt_email, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addComponent(rdo_nam, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(rdo_nu, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(jScrollPane2)
                    .addComponent(txt_sodienthoai))
                .addContainerGap())
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txt_tenkhachhang, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txt_ngaysinh, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7))
                .addGap(10, 10, 10)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(rdo_nam)
                    .addComponent(rdo_nu)
                    .addComponent(jLabel4))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txt_sodienthoai, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(5, 5, 5)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(txt_email, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 216, Short.MAX_VALUE)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addComponent(jLabel5)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );

        jPanel8.setBackground(new java.awt.Color(255, 255, 255));
        jPanel8.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204)));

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

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(226, 226, 226)
                .addComponent(btn_them, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(78, 78, 78)
                .addComponent(btn_capnhat)
                .addGap(58, 58, 58)
                .addComponent(btn_lammoi)
                .addContainerGap(214, Short.MAX_VALUE))
        );

        jPanel8Layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {btn_capnhat, btn_lammoi, btn_them});

        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(31, 31, 31)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_them, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_capnhat)
                    .addComponent(btn_lammoi))
                .addContainerGap(42, Short.MAX_VALUE))
        );

        jPanel8Layout.linkSize(javax.swing.SwingConstants.VERTICAL, new java.awt.Component[] {btn_capnhat, btn_lammoi, btn_them});

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        javax.swing.GroupLayout pnlthietlapthongtinkhachhangLayout = new javax.swing.GroupLayout(pnlthietlapthongtinkhachhang);
        pnlthietlapthongtinkhachhang.setLayout(pnlthietlapthongtinkhachhangLayout);
        pnlthietlapthongtinkhachhangLayout.setHorizontalGroup(
            pnlthietlapthongtinkhachhangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlthietlapthongtinkhachhangLayout.setVerticalGroup(
            pnlthietlapthongtinkhachhangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, 565, Short.MAX_VALUE)
        );

        Tabs.addTab("Thiết Lập Thông Tin Khách Hàng", pnlthietlapthongtinkhachhang);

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
        if (txt_timkiem.getText().trim().isEmpty()) {
            XDialog.alert("Mời Nhập số cần tìm");
            return;
        }
        String regexsdt = "^(0[3|5|7|8|9])[0-9]{8}$";
        if (!txt_timkiem.getText().trim().matches(regexsdt)) {
            XDialog.alert("Vui lòng nhập đúng định dạng SĐT");
            return;
        }
        String SDT = txt_timkiem.getText().trim();
        this.fillTableBySDT(SDT);
    }//GEN-LAST:event_txt_timkiemActionPerformed

    private void txt_sodienthoaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txt_sodienthoaiActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txt_sodienthoaiActionPerformed

    private void tbl_danhsachkhachhangMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tbl_danhsachkhachhangMouseClicked
        // TODO add your handling code here:
        if (evt.getClickCount() == 2) {
            this.edit();
        }


    }//GEN-LAST:event_tbl_danhsachkhachhangMouseClicked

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

        index = tbl_danhsachkhachhang.getSelectedRow();
        if (index != -1) {
            setselectKH = lstkhachhangs.get(index);   // hoặc lấy từ model
            khachhangDuocChon = setselectKH; // gán vào biến để lấy về JFrame cha

            if (setselectKH != null) {
                panel.setfromkhDH(setselectKH);
                this.dispose();
            } else {
                XDialog.alert("Vui lòng chọn Khách hàng");
            }
        } else {
            XDialog.alert("Vui lòng chọn Khách hàng");
        }
    }//GEN-LAST:event_btn_chonActionPerformed

    private void txt_emailActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txt_emailActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txt_emailActionPerformed

    private void txt_ngaysinhActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txt_ngaysinhActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txt_ngaysinhActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                banhangJPanel fakePanel = new banhangJPanel(); // tạo panel giả
                thongtinkhachhangDHJDialog dialog = new thongtinkhachhangDHJDialog(new javax.swing.JFrame(), true, fakePanel);
                dialog.setVisible(true);
            }
        });
    }

    void clear() {
        txt_diachi.setText("");
        txt_sodienthoai.setText("");
        txt_tenkhachhang.setText("");
        rdo_nam.setSelected(false);
        rdo_nu.setSelected(false);
        txt_email.setText("");
        txt_ngaysinh.setText("");
    }

    public String maDCKH() {
        String prefix = "DCKH-";
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder();

        Random random = new Random();
        for (int i = 0; i < 6; i++) {
            int index1 = random.nextInt(chars.length());
            sb.append(chars.charAt(index1));
        }

        return prefix + sb.toString();
    }

    public String maKH() {
        String prefix = "KH-";
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder();

        Random random = new Random();
        for (int i = 0; i < 6; i++) {
            int index1 = random.nextInt(chars.length());
            sb.append(chars.charAt(index1));
        }

        return prefix + sb.toString();
    }
    // Chỉ cho phép nhập số 0-9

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
    private javax.swing.JPanel jPanel8;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JPanel pnlthietlapthongtinkhachhang;
    private javax.swing.JPanel pnlthongtinkhachhang;
    private javax.swing.JRadioButton rdo_nam;
    private javax.swing.JRadioButton rdo_nu;
    private javax.swing.JTable tbl_danhsachkhachhang;
    private javax.swing.JTextArea txt_diachi;
    private javax.swing.JTextField txt_email;
    private javax.swing.JTextField txt_ngaysinh;
    private javax.swing.JTextField txt_sodienthoai;
    private javax.swing.JTextField txt_tenkhachhang;
    private javax.swing.JTextField txt_timkiem;
    // End of variables declaration//GEN-END:variables
}
