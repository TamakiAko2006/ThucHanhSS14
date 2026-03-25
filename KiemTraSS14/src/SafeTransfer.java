import java.sql.*;

public class SafeTransfer {

    static final String DB_URL = "jdbc:mysql://localhost:3306";
    static final String USER = "sa";
    static final String PASS = "123456";

    public static void main(String[] args) {

        String senderId = "ACC01";
        String receiverId = "ACC02";
        double amount = 1000;

        Connection conn = null;

        try {
            conn = DriverManager.getConnection(DB_URL, USER, PASS);

            conn.setAutoCommit(false);

            String checkSql = "SELECT Balance FROM Accounts WHERE AccountId = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setString(1, senderId);

            ResultSet rs = checkStmt.executeQuery();

            if (!rs.next()) {
                throw new Exception("Tài khoản gửi không tồn tại!");
            }

            double senderBalance = rs.getDouble("Balance");

            if (senderBalance < amount) {
                throw new Exception("Không đủ số dư để chuyển!");
            }

            CallableStatement callStmt = conn.prepareCall("{call sp_UpdateBalance(?, ?)}");

            callStmt.setString(1, senderId);
            callStmt.setDouble(2, -amount);
            callStmt.execute();

            callStmt.setString(1, receiverId);
            callStmt.setDouble(2, amount);
            callStmt.execute();

            conn.commit();
            System.out.println(" Chuyển khoản thành công!");

            String resultSql = "SELECT * FROM Accounts WHERE AccountId IN (?, ?)";
            PreparedStatement resultStmt = conn.prepareStatement(resultSql);
            resultStmt.setString(1, senderId);
            resultStmt.setString(2, receiverId);

            ResultSet resultRs = resultStmt.executeQuery();

            System.out.println("\n=== KẾT QUẢ SAU GIAO DỊCH ===");
            System.out.printf("%-10s %-20s %-10s\n", "ID", "Tên", "Số dư");

            while (resultRs.next()) {
                System.out.printf("%-10s %-20s %-10.2f\n",
                        resultRs.getString("AccountId"),
                        resultRs.getString("FullName"),
                        resultRs.getDouble("Balance"));
            }

        } catch (Exception e) {
            try {
                if (conn != null) {
                    conn.rollback();
                    System.out.println(" Giao dịch thất bại. Đã rollback!");
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }

            System.out.println("Lỗi: " + e.getMessage());

        } finally {
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}