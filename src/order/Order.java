package order;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.sql.*;

public class Order {
    public static void main(String[] args) {
        new WelcomeGUI();
    }
}

class WelcomeGUI {

    JFrame frame = new JFrame("Uno's Milk Tea");
    JTextArea receipt = new JTextArea();
    ArrayList<Integer> totalPrices = new ArrayList<>();

    String[] itemNames = {"Chocolate","Mocha","Caramel","Strawberry","Dark Chocolate","Matcha"};
    String[] imagePaths = {
            "file:/C:/Users/binag/Documents/NetBeansProjects/order/images/chocolate.jpg",
            "file:/C:/Users/binag/Documents/NetBeansProjects/order/images/mocha.jpg",
            "file:/C:/Users/binag/Documents/NetBeansProjects/order/images/caramel.jpg",
            "file:/C:/Users/binag/Documents/NetBeansProjects/order/images/strawberry.jpg",
            "file:/C:/Users/binag/Documents/NetBeansProjects/order/images/dark_choco.jpg",
            "file:/C:/Users/binag/Documents/NetBeansProjects/order/images/matcha.jpg"
    }; 
    int[] itemIds = {1,2,3,4,5,6};
    Connection conn = null;

    public WelcomeGUI() {
        // ===== DATABASE CONNECTION =====
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/uno","root","");
            JOptionPane.showMessageDialog(null,"Connected to Uno successfully!");
        } catch(Exception e) {
            JOptionPane.showMessageDialog(null,"Failed to connect to Uno.");
            e.printStackTrace();
        }

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000,700);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());

        Color itemBG = new Color(244,242,226);
        Color panelBrown = new Color(184,131,49);
        Color bottomBG = new Color(255,213,154);

        // ===== WELCOME PANEL WITH LOGO SIDE BY SIDE =====
        JPanel welcomePanel = new JPanel();
        welcomePanel.setBackground(Color.WHITE);
        welcomePanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10)); // center alignment with spacing

        try {
            ImageIcon logoIcon = new ImageIcon(new java.net.URL("file:/C:/Users/binag/Documents/NetBeansProjects/order/images/logo.jpg"));
            Image logoImg = logoIcon.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH);
            JLabel logoLabel = new JLabel(new ImageIcon(logoImg));
            welcomePanel.add(logoLabel); // logo on the left
        } catch(Exception e) {
            System.out.println("Logo not found!");
        }

        JLabel welcomeLabel = new JLabel("WELCOME TO UNO'S MILK TEA");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 28));
        welcomePanel.add(welcomeLabel); // text next to logo

        frame.add(welcomePanel, BorderLayout.NORTH);

        // ===== ITEMS PANEL (GRID 2 per row) =====
        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(itemBG);
        mainPanel.setLayout(new GridLayout(0,2,20,20)); // 2 columns, unlimited rows, spacing 20px

        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        frame.add(scrollPane, BorderLayout.CENTER);

        ArrayList<OrderItem> orderItems = new ArrayList<>();

        for(int i=0;i<itemNames.length;i++){
            int index = i;

            JPanel itemPanel = new JPanel();
            itemPanel.setLayout(new BorderLayout());
            itemPanel.setBackground(itemBG);
            itemPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY,1));

            // ===== IMAGE =====
            JLabel imgLabel = new JLabel();
            imgLabel.setHorizontalAlignment(SwingConstants.CENTER);
            imgLabel.setPreferredSize(new Dimension(150,150));
            try {
                ImageIcon icon = new ImageIcon(new java.net.URL(imagePaths[i]));
                Image img = icon.getImage().getScaledInstance(150,150,Image.SCALE_SMOOTH);
                imgLabel.setIcon(new ImageIcon(img));
            } catch(Exception e){
                imgLabel.setText("No Image");
                imgLabel.setForeground(Color.RED);
            }
            itemPanel.add(imgLabel, BorderLayout.NORTH);

            // ===== NAME =====
            JLabel name = new JLabel(itemNames[i], SwingConstants.CENTER);
            name.setFont(new Font("Arial", Font.BOLD, 18));
            name.setBorder(BorderFactory.createEmptyBorder(5,0,5,0));
            itemPanel.add(name, BorderLayout.CENTER);

            // ===== QUANTITY & BUY PANEL =====
            JPanel buyPanel = new JPanel();
            buyPanel.setBackground(itemBG);
            buyPanel.setLayout(new FlowLayout(FlowLayout.CENTER));

            JTextField qty12 = new JTextField(3);
            JCheckBox buy12 = new JCheckBox("12oz Buy");
            buyPanel.add(new JLabel("P29 Qty:"));
            buyPanel.add(qty12);
            buyPanel.add(buy12);

            JTextField qty22 = new JTextField(3);
            JCheckBox buy22 = new JCheckBox("22oz Buy");
            buyPanel.add(new JLabel("P39 Qty:"));
            buyPanel.add(qty22);
            buyPanel.add(buy22);

            // ===== ACTIONS =====
            buy12.addActionListener(e -> {
                try {
                    int q = Integer.parseInt(qty12.getText());
                    int price = q*29;
                    totalPrices.add(price);
                    receipt.append(itemNames[index]+" 12oz\t"+q+"\t"+price+"\n");
                    orderItems.add(new OrderItem(itemIds[index],"12oz",q,price));
                } catch(Exception ex){
                    JOptionPane.showMessageDialog(frame,"Invalid quantity");
                }
                buy12.setSelected(false);
            });

            buy22.addActionListener(e -> {
                try {
                    int q = Integer.parseInt(qty22.getText());
                    int price = q*39;
                    totalPrices.add(price);
                    receipt.append(itemNames[index]+" 22oz\t"+q+"\t"+price+"\n");
                    orderItems.add(new OrderItem(itemIds[index],"22oz",q,price));
                } catch(Exception ex){
                    JOptionPane.showMessageDialog(frame,"Invalid quantity");
                }
                buy22.setSelected(false);
            });

            itemPanel.add(buyPanel, BorderLayout.SOUTH);
            mainPanel.add(itemPanel);
        }

        // ===== BOTTOM PANEL =====
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
        bottomPanel.setBackground(bottomBG);

        JTextField totalField = new JTextField(10);
        totalField.setFont(new Font("Arial",Font.BOLD,24));
        totalField.setEditable(false);

        JButton compute = new JButton("Compute & Save");
        compute.setFont(new Font("Arial",Font.BOLD,18));
        compute.setBackground(panelBrown);
        compute.setForeground(Color.WHITE);

        compute.addActionListener(e -> {
            int sum=0;
            for(int p: totalPrices) sum+=p;

            if(sum==0){
                JOptionPane.showMessageDialog(frame,"No items selected");
                return;
            }
            totalField.setText("P"+sum);
            receipt.append("\n----------------\nTOTAL:\t"+sum+"\n");

            saveOrderToDB(sum, orderItems);
            totalPrices.clear();
            orderItems.clear();
        });

        bottomPanel.add(new JLabel("TOTAL:"));
        bottomPanel.add(totalField);
        bottomPanel.add(compute);
        frame.add(bottomPanel, BorderLayout.SOUTH);

        // ===== RECEIPT PANEL =====
        receipt.setEditable(false);
        receipt.setFont(new Font("Monospaced",Font.PLAIN,14));
        JScrollPane receiptScroll = new JScrollPane(receipt);
        receiptScroll.setPreferredSize(new Dimension(200,700));
        frame.add(receiptScroll, BorderLayout.EAST);

        frame.setVisible(true);
    }

    private void saveOrderToDB(int total, ArrayList<OrderItem> items){
        if(conn==null) return;
        try{
            String sqlOrder = "INSERT INTO orders (total) VALUES (?)";
            PreparedStatement psOrder = conn.prepareStatement(sqlOrder,Statement.RETURN_GENERATED_KEYS);
            psOrder.setDouble(1,total);
            psOrder.executeUpdate();

            ResultSet rs = psOrder.getGeneratedKeys();
            int orderId=0;
            if(rs.next()) orderId=rs.getInt(1);

            String sqlDetail = "INSERT INTO order_details (order_id, item_id, size, quantity, price) VALUES (?,?,?,?,?)";
            PreparedStatement psDetail = conn.prepareStatement(sqlDetail);
            for(OrderItem item: items){
                psDetail.setInt(1,orderId);
                psDetail.setInt(2,item.itemId);
                psDetail.setString(3,item.size);
                psDetail.setInt(4,item.quantity);
                psDetail.setDouble(5,item.price);
                psDetail.addBatch();
            }
            psDetail.executeBatch();
            JOptionPane.showMessageDialog(frame,"Order saved successfully!");
        }catch(Exception e){
            JOptionPane.showMessageDialog(frame,"Failed to save order!");
            e.printStackTrace();
        }
    }

    class OrderItem{
        int itemId; String size; int quantity; double price;
        OrderItem(int itemId,String size,int quantity,double price){
            this.itemId=itemId; this.size=size; this.quantity=quantity; this.price=price;
        }
    }
}
