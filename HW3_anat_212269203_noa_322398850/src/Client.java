import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.*;

public class Client {
	private String userName;
	private String password;
	private String status;
	private int year;
	
	public Client() {
		userName="";
		password="";
		status="";
		year=0;
	}
	public Client(String userName,String password,String status,int year) {
		this.userName=userName;
		this.password=password;
		this.status=status;
		this.year=year;
	}
	public Client(Client other) {
		this.userName=other.userName;
		this.password=other.password;
		this.status=other.status;
		this.year=other.year;
	}
	
	public void setUserName(String userName) {
		this.userName=userName;
	}
	public String setPassword(String password){
	    if (password.length() < 9)
	    	return"PASSWORD CAN'T BE LESS THAN 9";
	    boolean hasUpper = false;
	    boolean hasLower = false;
	    boolean hasDigit = false;
	    for (int i = 0; i < password.length(); i++) {
	        char c = password.charAt(i);
	        if (Character.isUpperCase(c)) 
	        	hasUpper = true;
	        if (Character.isLowerCase(c)) 
	        	hasLower = true;
	        if (Character.isDigit(c)) 
	        	hasDigit = true;
	    }
	    if (!hasUpper)
	    	return"Password must contain at least one uppercase letter";
	    else if (!hasLower)
	    	return"Password must contain at least one lowercase letter";
	    else if (!hasDigit)
	    	return"Password must contain at least one digit";
	    this.password = password;
	    return"Password accepted";       
	}
	public String setStatus(String status) {
		if(!(status.equalsIgnoreCase("student"))&&!(status.equalsIgnoreCase("teacher"))&&!(status.equalsIgnoreCase("other"))) 
			return"wrong input! TRY AGAIN (student/teacher/other)";
		this.status=status;
		return"valid";
	}
	public String setYear(String year) {
		    if (year== null || year.isEmpty()) 
		        return "Invalid input: years cannot be empty";

		    for (int i = 0; i < year.length(); i++) {
		        if (!Character.isDigit(year.charAt(i))) {
		            return "Invalid input";
		        }
		    }
		    int years = Integer.parseInt(year);
		    if (years < 0) {
		        return "Invalid input: years cannot be negative";
		    }
		    this.year = years;
		    return "valid";
		}

	public String getUserName() {
		return userName;
	}
	public String getPassword() {
		return password;
	}
	public String getStatus() {
		return status;
	}
	
	public int getYear() {
		return year;
	}
	@Override
	public boolean equals(Object obj) {
	    if (!(obj instanceof Client))
	    	return false;
	    Client other = (Client) obj;
	    return this.userName.equals(other.userName);
	}
	
	
	public void toStart()throws IOException
	{
		Socket socket=null;
		PrintWriter out=null;
		BufferedReader in=null;
		int choiceP=0;
		BufferedReader stdIn=null;
		Scanner s=new Scanner(System.in);
		while(choiceP==0) {
			System.out.println("Hello! what do you want to do?\n1.KnokKnock Protocol\n2.Ruppin Protocol");		
			String choice=s.nextLine();
		    if(choice.equals("1")||choice.equals("2")) {
			    choiceP=Integer.parseInt(choice);
		    }
		    else
			    System.out.println("wrong input' please choose 1 or 2");
		}
		if(choiceP==1) {
			try {
				socket = new Socket("127.0.0.1", 4444);
				out = new PrintWriter(socket.getOutputStream(), true);
				in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
			} catch (UnknownHostException e) {
				System.err.println("Don't know about host: your host.");
				System.exit(1);
			} catch (IOException e) {
				System.err.println("Couldn't get I/O for the connection to: your host.");
				System.exit(1);
			}
		
			stdIn = new BufferedReader(new InputStreamReader(System.in));
			String fromServer;
			String fromUser;
			while ((fromServer = in.readLine()) != null) {
				System.out.println("Server: " + fromServer);
				if (fromServer.equals("Bye."))
					break;
				fromUser = stdIn.readLine();
				if (fromUser != null) {
					System.out.println("Client: " + fromUser);
					out.println(fromUser);
				}
			}
		}
		if(choiceP==2) {
			try {
				socket=new Socket("127.0.0.1",4445);
				out=new PrintWriter(socket.getOutputStream(),true);
				in=new BufferedReader(new InputStreamReader(socket.getInputStream()));
			}catch(UnknownHostException e){
				System.err.println("Don't know about host: your host.");
				System.exit(1);
			} catch (IOException e) {
				System.err.println("Couldn't get I/O for the connection to: your host.");
				System.exit(1);
			}
			stdIn = new BufferedReader(new InputStreamReader(System.in));
			String fromServer;
			String fromUser;
			 while ((fromServer = in.readLine()) != null) {
				    if(fromServer.equals("BYE"))
					    break;
			        if (fromServer.equals("end")) {
			            fromUser = stdIn.readLine();
			            if (fromUser != null) {
			                System.out.println("Client: " + fromUser);
			                out.println(fromUser);
			            }
			            continue; 
			        }
			        System.out.println("Server: " + fromServer);
			        if (fromServer.equals("Bye")) {
			            break;
			        }
			    }
		}
		s.close();
		out.close();
	    in.close();
	    stdIn.close();
	    socket.close();
		}
}
