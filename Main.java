import java.sql.*;
import java.util.Scanner;

public class Main {

    static final String URL = "jdbc:mysql://localhost:3306/shopdb";
    static final String USER = "root";
    static final String PASS = "anvi@27";

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(URL, USER, PASS);

            while (true) {
                System.out.println("\n1. Add Product");
                System.out.println("2. View Products");
                System.out.println("3. Buy Product");
                System.out.println("4. Exit");
                System.out.print("Choose: ");
                int ch = sc.nextInt();

                if (ch == 1) {
                    sc.nextLine();
                    System.out.print("Product Name: ");
                    String name = sc.nextLine();
                    System.out.print("Price: ");
                    double price = sc.nextDouble();
                    System.out.print("Stock: ");
                    int stock = sc.nextInt();

                    PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO products(name, price, stock) VALUES (?, ?, ?)");
                    ps.setString(1, name);
                    ps.setDouble(2, price);
                    ps.setInt(3, stock);
                    ps.executeUpdate();
                    System.out.println("Product Added!");

                } else if (ch == 2) {
                    Statement st = con.createStatement();
                    ResultSet rs = st.executeQuery("SELECT * FROM products");
                    while (rs.next()) {
                        System.out.println(rs.getInt("id") + " | " +
                                rs.getString("name") + " | ₹" +
                                rs.getDouble("price") + " | Stock: " +
                                rs.getInt("stock"));
                    }

                } else if (ch == 3) {
                    System.out.print("Enter Product ID: ");
                    int id = sc.nextInt();
                    System.out.print("Quantity: ");
                    int qty = sc.nextInt();

                    PreparedStatement ps1 = con.prepareStatement(
                        "SELECT * FROM products WHERE id=?");
                    ps1.setInt(1, id);
                    ResultSet rs = ps1.executeQuery();

                    if (rs.next()) {
                        int stock = rs.getInt("stock");
                        String name = rs.getString("name");
                        double price = rs.getDouble("price");

                        if (qty <= stock) {
                            double total = price * qty;

                            PreparedStatement order = con.prepareStatement(
                                "INSERT INTO orders(product_name, quantity, total) VALUES (?, ?, ?)");
                            order.setString(1, name);
                            order.setInt(2, qty);
                            order.setDouble(3, total);
                            order.executeUpdate();

                            PreparedStatement update = con.prepareStatement(
                                "UPDATE products SET stock=stock-? WHERE id=?");
                            update.setInt(1, qty);
                            update.setInt(2, id);
                            update.executeUpdate();

                            System.out.println("Order Successful! Bill = ₹" + total);
                        } else {
                            System.out.println("Not enough stock!");
                        }
                    }

                } else {
                    break;
                }
            }

            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
