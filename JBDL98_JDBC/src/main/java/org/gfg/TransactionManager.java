package org.gfg;

import java.sql.*;

public class TransactionManager {

    public static void main(String[] args) {
        // Money sending application

        try {
            Connection connection = ConnectManager.getConnection("jdbc:mysql://localhost:3306/jbdl98","root", "System@1408");

            System.out.println("Connection is established...");

            double transferAmount = 100;

            // check the balance - step 1

            PreparedStatement preparedStatement = connection.prepareStatement("select * from Account where accountId = ?");
            preparedStatement.setInt(1,1001);

            ResultSet resultSet = preparedStatement.executeQuery();

            double availableBalance = 0.0;


            while (resultSet.next()){
                System.out.println("inside the resuklt sert");
                availableBalance = resultSet.getDouble("balance");
            }

            System.out.println(availableBalance);
            if (availableBalance>=transferAmount){

                // debit the money - step 2
                connection.setAutoCommit(false); // from this line it will not perform any db operation, it will maintain the updated in their cache
             PreparedStatement sender =   connection.prepareStatement("update Account set balance = balance - ? where accountId = ?");
             sender.setDouble(1,transferAmount);
             sender.setInt(2,1001);

               int senderStatus = sender.executeUpdate();

               // int c = 10/0; // this line will case the exception

               // credit the money - step -2
                PreparedStatement receiver =   connection.prepareStatement("update Account set balance = balance + ? where accountId = ?");
                receiver.setDouble(1,transferAmount);
                receiver.setInt(2,1002);

                int receiverStatus =    receiver.executeUpdate();

                connection.commit(); // at this line data will be persisted

                System.out.println("sender: "+senderStatus + " receiver: "+receiverStatus);


            }else {
                System.out.println("Balance is not sufficient");
            }

        }
        catch (SQLTimeoutException e){
            System.out.println("Connection is not established: SQLTimeoutException:" + e.getMessage());

        }
        catch (SQLException e){
            System.out.println("Connection is not established: SQLException: "+e.getMessage());
        }
        catch (Exception e){

        }
    }
}
