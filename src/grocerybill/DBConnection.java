package grocerybill;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
 
	private static final String URL = "jdbc:postgresql://localhost:5432/Grocery_app";
	
    private static final String USER = "postgres";
    private static final String PASS = "ashok"; 

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
