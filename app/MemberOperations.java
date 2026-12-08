import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class MemberOperations{

    //log in with an email, returns the member_id or -1 if no member has that email
    public int login(String email){
        String SQL = "SELECT member_id, first_name, last_name FROM member WHERE email=?";
        try(Connection conn = DBConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(SQL)){
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            if(rs.next()){
                System.out.println("Welcome " + rs.getString("first_name") + " " + rs.getString("last_name") + "!");
                return rs.getInt("member_id");
            }
            System.out.println("No member has the email " + email);

        }catch(SQLException ex){
            System.out.println(ex.getMessage());
        }
        return -1;
    }

    //register a new member, returns the new member_id or -1
    public int registerMember(String firstName, String lastName, String email, Date dateOfBirth, String gender, String phone){
        if(!email.contains("@")){
            System.out.println("That is not a valid email.");
            return -1;
        }
        String SQL = "INSERT INTO member(first_name,last_name,email,date_of_birth,gender,phone) VALUES(?,?,?,?,?,?)";
        try(Connection conn = DBConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(SQL)){
            pstmt.setString(1, firstName);
            pstmt.setString(2, lastName);
            pstmt.setString(3, email);
            pstmt.setDate(4, dateOfBirth);
            pstmt.setString(5, gender);
            pstmt.setString(6, phone);
            pstmt.executeUpdate();
            System.out.println("Member registered successfully!");

        }catch(SQLException ex){
            System.out.println(ex.getMessage());
            return -1;
        }
        return login(email);
    }

    //print the member's info
    public void printProfile(int memberId){
        String SQL = "SELECT * FROM member WHERE member_id=?";
        try(Connection conn = DBConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(SQL)){
            pstmt.setInt(1, memberId);
            ResultSet rs = pstmt.executeQuery();
            if(rs.next()){
                System.out.println(rs.getString("first_name") + " | " + rs.getString("last_name") + " | " + rs.getString("email") + " | " + rs.getString("phone")
                + " | " + rs.getDate("date_of_birth") + " | " + rs.getString("gender") + " | goal weight: " + rs.getString("goal_weight"));
            }

        }catch(SQLException ex){
            System.out.println(ex.getMessage());
        }
    }

    //update the member's name, email and phone
    public void updateProfile(int memberId, String firstName, String lastName, String email, String phone){
        if(!email.contains("@")){
            System.out.println("That is not a valid email.");
            return;
        }
        String SQL = "UPDATE member SET first_name=?, last_name=?, email=?, phone=? WHERE member_id=?";
        try(Connection conn = DBConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(SQL)){
            pstmt.setString(1, firstName);
            pstmt.setString(2, lastName);
            pstmt.setString(3, email);
            pstmt.setString(4, phone);
            pstmt.setInt(5, memberId);
            pstmt.executeUpdate();
            System.out.println("Profile updated!");

        }catch(SQLException ex){
            System.out.println(ex.getMessage());
        }
    }

    //set the member's fitness goal (target weight)
    public void setGoalWeight(int memberId, double goalWeight){
        String SQL = "UPDATE member SET goal_weight=? WHERE member_id=?";
        try(Connection conn = DBConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(SQL)){
            pstmt.setDouble(1, goalWeight);
            pstmt.setInt(2, memberId);
            pstmt.executeUpdate();
            System.out.println("Goal updated!");

        }catch(SQLException ex){
            System.out.println(ex.getMessage());
        }
    }

    //log new health metrics, its always a new row so the old ones are kept
    public void logMetric(int memberId, double weight, double height, int heartRate){
        String SQL = "INSERT INTO health_metric(member_id,weight_kg,height_cm,heart_rate) VALUES(?,?,?,?)";
        try(Connection conn = DBConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(SQL)){
            pstmt.setInt(1, memberId);
            pstmt.setDouble(2, weight);
            pstmt.setDouble(3, height);
            pstmt.setInt(4, heartRate);
            pstmt.executeUpdate();
            System.out.println("Metrics saved!");

        }catch(SQLException ex){
            System.out.println(ex.getMessage());
        }
    }

    //print every metric the member has logged
    public void printHealthHistory(int memberId){
        String SQL = "SELECT * FROM health_metric WHERE member_id=? ORDER BY recorded_at";
        try(Connection conn = DBConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(SQL)){
            pstmt.setInt(1, memberId);
            ResultSet rs = pstmt.executeQuery();
            while(rs.next()){
                System.out.println(rs.getTimestamp("recorded_at") + " | " + rs.getDouble("weight_kg") + " kg | " + rs.getDouble("height_cm") + " cm | " + rs.getInt("heart_rate") + " bpm");
            }

        }catch(SQLException ex){
            System.out.println(ex.getMessage());
        }
    }

    //print the upcoming classes using the class_schedule view
    public void printUpcomingClasses(){
        String SQL = "SELECT * FROM class_schedule WHERE start_time > CURRENT_TIMESTAMP ORDER BY start_time";
        try(Connection conn = DBConnection.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(SQL)){
            while(rs.next()){
                System.out.println(rs.getInt("class_id") + " | " + rs.getString("class_name") + " | " + rs.getString("first_name") + " " + rs.getString("last_name")
                + " | " + rs.getString("room_name") + " | " + rs.getTimestamp("start_time") + " | " + rs.getInt("registered") + "/" + rs.getInt("capacity") + " spots taken");
            }

        }catch(SQLException ex){
            System.out.println(ex.getMessage());
        }
    }

    //register for a class (the trigger stops it if the class is full)
    public void registerForClass(int memberId, int classId){
        String SQL = "INSERT INTO class_registration(member_id,class_id) VALUES(?,?)";
        try(Connection conn = DBConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(SQL)){
            pstmt.setInt(1, memberId);
            pstmt.setInt(2, classId);
            pstmt.executeUpdate();
            System.out.println("Registered for the class!");

        }catch(SQLException ex){
            System.out.println(ex.getMessage());
        }
    }
}



