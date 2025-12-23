import java.io.*;
import java.util.*;
public class RuppinRegistrationProtocol {
	private static final int NEW = 0;
    private static final int SENTSTART = 1;
    private static final int PUTUSERNAME = 2;
    private static final int CHECKUSERNAME = 3;
    private static final int PUTPASSWORD = 4;
    private static final int PUTSTATUS = 5;
    private static final int PUTYEARS=6;
    private static final int CHECKPASSWORD=8;
    private static final int INFORMATION=9;
    private static final int CHANGEUSERNAME=10;
    private static final int CHANGEINFORMATION=11;
    private static final int CHANGEPASSWORD=12;
    private static final int CHANGESTATUS=13;
    private static final int CHANGEYEAR=14;
    private List<Client> clientState;
    public RuppinRegistrationProtocol(List<Client> clientState) {
    	this.clientState=clientState;
    }
    private int state = NEW;
    private Client currentClient = new Client();
    private Client cl=null;
    private int update=1;
    public Queue<String> processInput(String theInput) {
        Queue<String> messages = new LinkedList<>();
        switch (state) {
            case NEW:
                messages.add("Do you want to register? (yes/no)");
                state = SENTSTART;
                messages.add("end");
                break;
            case SENTSTART:
                if (theInput.equalsIgnoreCase("yes")) {
                    messages.add("Enter a username:");
                    state = PUTUSERNAME;
                } else if (theInput.equalsIgnoreCase("no")) {
                    messages.add("Username:");
                    state = CHECKUSERNAME;
                } else 
                    messages.add("You're supposed to say \"yes\" or \"no\"");
                messages.add("end");
                break;

            case PUTUSERNAME:
                messages.add("Checking name...");
                currentClient.setUserName(theInput);
                synchronized(clientState) {
                 if (clientState.contains(currentClient)) 
                     messages.add("Name not OK. Username exists. Choose a different name");
                 else {
                     messages.add("OK. Enter a strong password");
                     state = PUTPASSWORD;
                 }
                }
                messages.add("end");
                break;

            case PUTPASSWORD:
                String passResult = currentClient.setPassword(theInput);
                messages.add(passResult);
                if (passResult.equals("Password accepted")) {
                    state = PUTSTATUS;
                    messages.add("What is your academic status? (student/teacher/other)");
                }
                messages.add("end");
                break;
            case PUTSTATUS:
            	String statusResult=currentClient.setStatus(theInput);
            	if(statusResult.equals("valid")) {
            		state=PUTYEARS;
            		messages.add("how many years have you been at RUPPIN?");
            	}
            	else
            		messages.add(statusResult);
            	messages.add("end");
            	break;
            case PUTYEARS:
            	String yearResult=currentClient.setYear(theInput);
            	if(yearResult.equals("valid")) {
            		synchronized(clientState) {
            		 clientState.add(currentClient);
            		 if (clientState.size() % 3 == 0) {
            			    backupClientsToCSV();
            			}
            		}
            		messages.add("Registration complete!");
            		messages.add("BYE");
            	}
            	else
            		messages.add(yearResult);
            	messages.add("end");
            	break;
            case CHECKUSERNAME:
            	Client tempClient=new Client();
            	tempClient.setUserName(theInput);
            	cl=null;
            	boolean find=false;
            	synchronized(clientState) {
            	for(Client c:clientState) {
            		if(c.equals(tempClient)) {
            			cl=c;
            			messages.add("Password:");
            			state=CHECKPASSWORD;
            			find=true;
            			break;
            		}
            	}
            	}            	
            	if(!find)
            	  messages.add("Can't find your userName, try again");
            	messages.add("end");
            	break;
            case CHECKPASSWORD:
            	if(cl.getPassword().equals(theInput)){
            		messages.add("welcome back, "+cl.getUserName());
            		messages.add("last time you defined yourself as "+cl.getStatus()+" for "+cl.getYear()+" years");
            		messages.add("do you want to change your information? (yes/no)");
            		state=INFORMATION;
            	}
            	else
            		messages.add("WRONG PASSWORD , please try again");
            	messages.add("end");
            	break;
            case INFORMATION:
            	if(theInput.equalsIgnoreCase("no")) {
            		messages.add("OK, BYE!");
            		messages.add("BYE");
            	}
            	else { if(theInput.equalsIgnoreCase("yes")) {
            		messages.add("do you want to change your username? (yes/no)");
            		state=CHANGEINFORMATION;
            	}    	
            	else
            		messages.add("you're supposed to say \"yes\" or \"no\"");
            	}
            	messages.add("end");
            	break;
            case CHANGEINFORMATION:
            	if(theInput.equalsIgnoreCase("Yes")) {
            		switch(update) {
            		case 1:
            			messages.add("Enter new username:");
                		state=CHANGEUSERNAME;
                		break;
            		case 2:
            			messages.add("Enter new password");
                		state=CHANGEPASSWORD;
                		break;
            		case 3:
            			messages.add("Enter new status (student/teacher/other)");
                		state=CHANGESTATUS;
                		break;
            		case 4:
            			messages.add("Enter years of study");
                		state=CHANGEYEAR;
                		break;
            		}
            	}
            	else if(theInput.equalsIgnoreCase("no")) {
            		switch(update) {
            		case 1:
            			messages.add("do you want to change your password? (yes/no)");
            			update=2;
            			break;
            		case 2:
            			messages.add("do you want to update your status?(yes/no)");
            			update=3;
            			break;
            		case 3:
            			messages.add("Do you want to update your years at RUPPIN? (yes/no)");
            			update=4;
            			break;
            		case 4:
            			messages.add("Thanks. Your information has been updated");
            			messages.add("BYE");
            			break;
            		}
            	}
            	else
            		messages.add("you're supposed to say \"yes\" or \"no\"");
            	messages.add("end");
            	break;
            	
            case CHANGEUSERNAME:
            	currentClient.setUserName(theInput);
            	synchronized(clientState){
            	if(!(clientState.contains(currentClient))) {
            		cl.setUserName(theInput);
            		messages.add("username updated successfully");
            		messages.add("do you want to change your password? (yes/no)");
            		update=2;
            		state=CHANGEINFORMATION;
            	}
            	else
            		messages.add("Name not OK. Username exists. Choose a different name");
            	}
            	messages.add("end");
            	break;
            case CHANGEPASSWORD:
            	String passresult=cl.setPassword(theInput);
            	if(passresult.equals("Password accepted")) {
            		messages.add("password updated successfully");
            		messages.add("do you want to update your status?(yes/no)");
            		update=3;
            		state=CHANGEINFORMATION;
            	}
            	else
            		messages.add(passresult);
            	messages.add("end");
            	break;
            case CHANGESTATUS:
            	String statusresult=cl.setStatus(theInput);
            	if(statusresult.equals("valid")) {
            		messages.add("status updated successfully!");
            		messages.add("Do you want to update your years at RUPPIN? (yes/no)");
            		update=4;
            		state=CHANGEINFORMATION;
            	}
            	else
            		messages.add(statusresult);
            	messages.add("end");
            	break;
            case CHANGEYEAR:
            	String yearresult=cl.setYear(theInput);
            	if(yearresult.equals("valid")) {
            		messages.add("years updated successfully!");
            		messages.add("Thanks. Your information has been updated");
            		messages.add("BYE");
            	}
            	else
            		messages.add(yearresult);
            	messages.add("end");
            	break;
        }
        return messages;
    }
    private void backupClientsToCSV() {
    	synchronized(clientState) {
        int size = clientState.size();
        if (size % 3 != 0 || size == 0) {
            return;  
        }
        String date = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String fileName = "backup_" + date + ".csv";
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
          for(int i=clientState.size()-3;i<clientState.size();i++)
        	  writer.println(clientState.get(i).getUserName()+" , "+clientState.get(i).getPassword()+" , "+clientState.get(i).getStatus()+" , "+clientState.get(i).getYear());
            System.out.println("Backup created: " + fileName );
            
        } catch (IOException e) {
            System.err.println("Failed to create backup file: " + e.getMessage());
        }
    	}
    }
}
