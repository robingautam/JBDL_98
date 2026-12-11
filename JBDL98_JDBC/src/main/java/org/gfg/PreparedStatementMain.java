package org.gfg;

import java.sql.*;

public class PreparedStatementMain {

    public static void main(String[] args) {
        try {
            Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/jbdl98","root","System@1408");
            System.out.println("Connection is established");

            // Inserting the data

//            PreparedStatement preparedStatement = connection.prepareStatement("INSERT INTO student VALUES (?,?,?)");
//
//            preparedStatement.setInt(1,1001);
//            preparedStatement.setString(2,"Kajal");
//            preparedStatement.setString(3,"Shikha");
//
//            int result = preparedStatement.executeUpdate();
//
//            System.out.println("Row Updated: "+result);

            // Updating the data

//            PreparedStatement preparedStatement = connection.prepareStatement("update student set email=? where id=?");
//            preparedStatement.setString(1,"kajal@gmail.com");
//            preparedStatement.setInt(2,1001);
//
//            int result = preparedStatement.executeUpdate();
//
//            System.out.println("Row Updated: "+result);


            // Delete the data
//            PreparedStatement preparedStatement = connection.prepareStatement("delete from student where id=?");
//
//            preparedStatement.setInt(1,1001);
//
//            int result = preparedStatement.executeUpdate();
////
//           System.out.println("Row deleted: "+result);

            // fetch the data
            PreparedStatement preparedStatement = connection.prepareStatement("select * from student where id = ?");

            preparedStatement.setInt(1,2);

           ResultSet resultSet = preparedStatement.executeQuery();

           while (resultSet.next()){
              int id = resultSet.getInt("id");
              String name = resultSet.getString("name");
              String email = resultSet.getString("email");

              Student student = new Student();
              student.setId(id);
              student.setName(name);
              student.setEmail(email);

               System.out.println(student);
           }

        }
        catch (SQLTimeoutException e){
            System.out.println("Connection is not established: SQLTimeoutException:" + e.getMessage());

        }
        catch (SQLException e){
            System.out.println("Connection is not established: SQLException: "+e.getMessage());
        }
    }
}
