import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {
    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3307/auditorium_db",
                "root",
                "namita"
            );

            return con;

        } catch (Exception e) {
           e.printStackTrace();
          System.out.println(e);
           return null;
        }
    }
}
