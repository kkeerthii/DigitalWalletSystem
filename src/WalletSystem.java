import java.sql.*;
import java.util.Scanner;

public class WalletSystem {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        try {

            Connection con = DBConnection.getConnection();

            System.out.println("===== DIGITAL WALLET SYSTEM =====");

            System.out.print("Enter Username: ");
            String username = sc.next();

            System.out.print("Enter Password: ");
            String password = sc.next();

            String loginQuery = "SELECT * FROM users WHERE username=? AND password=?";

            PreparedStatement ps = con.prepareStatement(loginQuery);

            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if(rs.next()) {

                int userId = rs.getInt("user_id");

                while(true) {

                    System.out.println("\n1. Check Balance");
                    System.out.println("2. Transfer Money");
                    System.out.println("3. Transaction History");
                    System.out.println("4. Exit");

                    System.out.print("Choose Option: ");

                    int choice = sc.nextInt();

                    switch(choice) {

                        case 1:
                            checkBalance(con, userId);
                            break;

                        case 2:
                            transferMoney(con, userId);
                            break;

                        case 3:
                            transactionHistory(con, userId);
                            break;

                        case 4:
                            System.out.println("Thank You");
                            System.exit(0);

                        default:
                            System.out.println("Invalid Choice");
                    }
                }

            } else {

                System.out.println("Invalid Login");
            }

        } catch(Exception e) {

            System.out.println(e);
        }
    }

    static void checkBalance(Connection con, int userId) throws Exception {

        String query = "SELECT wallet_balance FROM users WHERE user_id=?";

        PreparedStatement ps = con.prepareStatement(query);

        ps.setInt(1, userId);

        ResultSet rs = ps.executeQuery();

        if(rs.next()) {

            System.out.println("Wallet Balance: Rs. " + rs.getDouble("wallet_balance"));
        }
    }

    static void transferMoney(Connection con, int senderId) throws Exception {

        System.out.println("1. Transfer using User ID");
        System.out.println("2. Transfer using Username");

        System.out.print("Choose Option: ");

        int option = sc.nextInt();

        int receiverId;

        if(option == 1) {

            System.out.print("Enter Receiver ID: ");

            receiverId = sc.nextInt();
        }

        else if(option == 2) {

            System.out.print("Enter Receiver Username: ");

            String receiverUsername = sc.next();

            String findUser = "SELECT user_id FROM users WHERE username=?";

            PreparedStatement findPs = con.prepareStatement(findUser);

            findPs.setString(1, receiverUsername);

            ResultSet findRs = findPs.executeQuery();

            if(findRs.next()) {

                receiverId = findRs.getInt("user_id");

            } else {

                System.out.println("User Not Found");
                return;
            }
        }

        else {

            System.out.println("Invalid Option");
            return;
        }

        System.out.print("Enter Amount: ");
        double amount = sc.nextDouble();

        System.out.print("Enter PIN: ");
        int pin = sc.nextInt();

        String pinQuery = "SELECT * FROM users WHERE user_id=? AND pin=?";

        PreparedStatement pinPs = con.prepareStatement(pinQuery);

        pinPs.setInt(1, senderId);
        pinPs.setInt(2, pin);

        ResultSet pinRs = pinPs.executeQuery();

        if(!pinRs.next()) {

            System.out.println("Wrong PIN");
            return;
        }

        con.setAutoCommit(false);

        try {

            String debit = "UPDATE users SET wallet_balance = wallet_balance - ? " +
                    "WHERE user_id=? AND wallet_balance>=?";

            PreparedStatement debitPs = con.prepareStatement(debit);

            debitPs.setDouble(1, amount);
            debitPs.setInt(2, senderId);
            debitPs.setDouble(3, amount);

            int debitResult = debitPs.executeUpdate();

            if(debitResult == 0) {

                System.out.println("Insufficient Balance");

                con.rollback();

                return;
            }

            String credit = "UPDATE users SET wallet_balance = wallet_balance + ? " +
                    "WHERE user_id=?";

            PreparedStatement creditPs = con.prepareStatement(credit);

            creditPs.setDouble(1, amount);
            creditPs.setInt(2, receiverId);

            creditPs.executeUpdate();

            String transaction = "INSERT INTO transactions(sender_id,receiver_id,amount) " + "VALUES(?,?,?)";

            PreparedStatement transPs = con.prepareStatement(transaction);

            transPs.setInt(1, senderId);
            transPs.setInt(2, receiverId);
            transPs.setDouble(3, amount);

            transPs.executeUpdate();

            con.commit();

            System.out.println("Transfer Successful");

        } catch(Exception e) {

            con.rollback();

            System.out.println("Transaction Failed");
        }

        finally {

            con.setAutoCommit(true);
        }
    }

    static void transactionHistory(Connection con, int userId) throws Exception {

        String query =
                "SELECT t.transaction_id, " +
                "u1.username AS sender, " +
                "u2.username AS receiver, " +
                "t.amount, " +
                "t.transaction_date " +
                "FROM transactions t " +
                "JOIN users u1 ON t.sender_id = u1.user_id " +
                "JOIN users u2 ON t.receiver_id = u2.user_id " +
                "WHERE sender_id=? OR receiver_id=?";

        PreparedStatement ps = con.prepareStatement(query);

        ps.setInt(1, userId);
        ps.setInt(2, userId);

        ResultSet rs = ps.executeQuery();

        System.out.println("\n===== TRANSACTIONS =====");

        boolean found = false;

        while(rs.next()) {

            found = true;

            System.out.println(
                    rs.getInt("transaction_id")
                    + " | "
                    + rs.getString("sender")
                    + " -> "
                    + rs.getString("receiver")
                    + " | Rs."
                    + rs.getDouble("amount")
                    + " | "
                    + rs.getTimestamp("transaction_date")
            );
        }

        if(!found) {

            System.out.println("No Transactions Found");
        }    
    }
}