package connect;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class BankingSystem {
	static Scanner sc=new Scanner(System.in);
	public static void registeruser(Connection con) throws SQLException{
		String query="insert into user(name,email,pin) values(?,?,?)";
		System.out.println("Enter the name:");
		String name=sc.next();
		System.out.println("Enter the email:");
		String email=sc.next();
		System.out.println("Enter the pin:");
		int pin=sc.nextInt();
		PreparedStatement ps=con.prepareStatement(query);
		ps.setString(1, name);
		ps.setString(2, email);
		ps.setInt(3, pin);
		int rows=ps.executeUpdate();
		if(rows>0) {
			System.out.println("Registered successfully");
		}
	}
	public static void createaccount(Connection con) throws SQLException {
		String query="insert into accounts(name,email,pin,initial amount)values(?,?,?)";
		System.out.println("Enter the name:");
		String name=sc.next();
		System.out.println("Enter the email:");
		String email=sc.next();
		System.out.println("Enter the initial amount");
		int balance=sc.nextInt();
		System.out.println("Enter the pin:");
		int pin=sc.nextInt();
		PreparedStatement ps=con.prepareStatement(query);
		ps.setString(1, name);
		ps.setString(2, email);
		ps.setInt(3, pin);
		ps.setInt(4, balance);
		int rows=ps.executeUpdate();
		if(rows>0) {
			System.out.println("Account Created");
			String query1="select accountnum from accounts where email=?";
			PreparedStatement ps1=con.prepareStatement(query1);
			ps1.setString(1, email);
			ResultSet rs=ps1.executeQuery();
			rs.next();
			System.out.println("Account number:"+rs.getInt(1));
		}
	}
	public static void loginaccount(Connection con) throws SQLException {
		System.out.println("Enter the Mail ID:");
		String email=sc.next();
		System.out.println("Enter the pin:");
		int pin=sc.nextInt();
		String query="select* from accounts where email=? and pin=?";
		PreparedStatement ps=con.prepareStatement(query);
		ps.setString(1, email);
		ps.setInt(2, pin);
		ResultSet rs=ps.executeQuery();
		if(rs.next()) {
			System.out.println("logged in successfully");
			int choice;
			do {
				System.out.println("Enter a choice 1.credit 2.debit 3.transer 4.check balance 5.exit");
				choice=sc.nextInt();
				switch(choice) {
				case 1:{
					creditamount(con,email);
					break;
				}
            		case 2:{
      				debitamount(con,email);
				    break;
			    }
			   case 3:{
				    transamount(con,email);
				    break;
				}
			  case 4:{
				   checkbalance(con,email);
				   break;
				}
			  case 5:{
					System.out.println("logged out");
				}
				}
			}
			while(choice!=5);
		}
		
		
	}
	public static void creditamount(Connection con, String email) throws SQLException {
        System.out.print("Enter Amount to Credit:");
        int creditamount = sc.nextInt();
        PreparedStatement ps = con.prepareStatement("update accounts set balance = balance + ? where email=?");
        ps.setInt(1, creditamount);
        ps.setString(2, email);
        if (ps.executeUpdate() > 0) {
            System.out.println("Amount Credited Successfully");
        }
    }
    public static void debitamount(Connection con, String email) throws SQLException {
        System.out.print("Enter Amount to Debit: ");
        int debitamount = sc.nextInt();
        PreparedStatement ps = con.prepareStatement("update accounts set balance = balance - ? where email=? and balance>=?");
        ps.setInt(1, debitamount);
        ps.setString(2, email);
        ps.setInt(3, debitamount);
        if (ps.executeUpdate() > 0) {
            System.out.println("Amount Debited Successfully");
        } else {
            System.out.println("Insufficient Balance");
        }
    }

    public static void transamount(Connection con, String email) throws SQLException {
        System.out.print("Enter Receiver Email: ");
        String transemail = sc.next();
        System.out.print("Enter Amount to Transfer: ");
        int transamount = sc.nextInt();
        String query1="update accounts set balance=balance-? where email=?";
        PreparedStatement ps1 = con.prepareStatement(query1);
        ps1.setInt(1, transamount);
        ps1.setString(2, email);
        String query2="update accounts set balance=balance+? where email=?";
        PreparedStatement ps2=con.prepareStatement(query2);
        ps2.setInt(1, transamount);
        ps2.setString(2, transemail);
        ps1.executeLargeUpdate();
        ps2.executeLargeUpdate();
    }
    public static void checkbalance(Connection con, String email) throws SQLException {
        PreparedStatement ps = con.prepareStatement( "select balance from accounts where email=?");
        ps.setString(1, email);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            System.out.println("Current Balance: " + rs.getInt(1));
        }
    }
		public static void loginuser(Connection con) throws SQLException {
		System.out.println("Enter the Mail ID:");
		String email=sc.next();
		System.out.println("Enter the pin:");
		int pin=sc.nextInt();
		String query="select*from user where email=? and pin=?";
		PreparedStatement ps=con.prepareStatement(query);
		ps.setString(1, email);
		ps.setInt(2, pin);
		ResultSet rs=ps.executeQuery();
		if(rs.next()) {
			System.out.println("Logged in successfully");
			int choice;
			do {
				System.out.println("Enter choice 1.Create account 2.Login to account 3.Logout");
				choice=sc.nextInt();
				switch(choice) {
				case 1:{
					createaccount(con);
					break;
				}
				case 2:{
					loginaccount(con);
					break;
				}
				case 3:{
					System.out.println("thankyou");
				}
				}
			}
			while(choice!=3);
		}
		else {
			System.out.println("password or username  is wrong");
		}
	}
	public static void main(String[] args) {
		int choice;
		String url="jdbc:mysql://localhost:3306/bankingsystem";
		String username="root";
		String password="tiger";
		Connection con;
		try {
		     con=DriverManager.getConnection(url,username,password);
		do {
			System.out.println("Enter the choice 1.Register 2.Login 3.Exit");
			choice=sc.nextInt();
			switch(choice) {
			case 1:{
				registeruser(con);
				break;
			}
			case 2:{
				loginuser(con);
				break;
			}
			case 3:{
				System.out.println("Thankyou");
			}
		}
	}
		while(choice!=3);
	}	catch(SQLException e) {
		System.out.println(e);
	}
		
		     
}
}
	