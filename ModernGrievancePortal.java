import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.io.*;

public class ModernGrievancePortal extends Frame {
    CardLayout cl = new CardLayout();
    Panel main = new Panel(cl);
    HashMap<String,String> students = new HashMap<>(), resolvers = new HashMap<>(), admins = new HashMap<>();
    ArrayList<Complaint> complaints = new ArrayList<>();
    String user = null;
    Color primary = new Color(106,90,205), accent = new Color(255,140,0), secondary = new Color(72,61,139);
    Color success = new Color(40,167,69), danger = new Color(220,53,69), bgLight = new Color(248,249,250);
    
    String csvFilePath = "complaints_data.csv";

    public ModernGrievancePortal() {
        setTitle("Grievance Management System"); setSize(900,600); setLayout(new BorderLayout());
        students.put("1001","pass1"); students.put("1002","pass2"); resolvers.put("res1","123"); admins.put("admin","admin123");
        
        loadComplaintsFromCSV();
        
        main.add(createHome(),"home"); main.add(createLogin("Student Portal","Student","stuDash"),"stuLogin");
        main.add(createLogin("Resolver Portal","Resolver","resDash"),"resLogin");
        main.add(createLogin("Admin Portal","Admin","admDash"),"admLogin");
        main.add(createStudentDash(),"stuDash"); main.add(createResolverDash(),"resDash"); main.add(createAdminDash(),"admDash");
        add(main); cl.show(main,"home");
        addWindowListener(new WindowAdapter(){public void windowClosing(WindowEvent e){System.exit(0);}});
        setVisible(true);
    }
    
    void saveComplaintsToCSV() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(csvFilePath))) {
            writer.println("Complaint_ID,Student_ID,Complaint_Text,Status,Priority,Resolver_Reply,Timestamp,Chat_Messages");
            
            for (int i = 0; i < complaints.size(); i++) {
                Complaint c = complaints.get(i);
                String status = c.closed ? "Closed" : (c.rep == null ? "Pending" : "Resolved");
                String reply = c.rep == null ? "" : escapeCSV(c.rep);
                String complaintText = escapeCSV(c.txt);
                String chatMessages = escapeCSV(c.getChatMessagesAsString());
                
                writer.println(String.format("%d,%s,\"%s\",%s,%s,\"%s\",%s,\"%s\"",
                    i + 1, c.stu, complaintText, status, c.priority, reply, 
                    c.timestamp != null ? c.timestamp : "N/A", chatMessages));
            }
            System.out.println("Complaints saved to " + csvFilePath);
        } catch (IOException e) {
            System.err.println("Error saving to CSV: " + e.getMessage());
        }
    }
    
    void loadComplaintsFromCSV() {
        File file = new File(csvFilePath);
        if (!file.exists()) {
            System.out.println("No existing CSV file found. Starting fresh.");
            return;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(csvFilePath))) {
            String line = reader.readLine();
            
            while ((line = reader.readLine()) != null) {
                String[] parts = parseCSVLine(line);
                if (parts.length >= 4) {
                    Complaint c = new Complaint(parts[1], unescapeCSV(parts[2]));
                    if (parts.length >= 5 && !parts[4].isEmpty()) {
                        c.priority = parts[4];
                    }
                    if (parts.length >= 6 && !parts[5].isEmpty()) {
                        c.rep = unescapeCSV(parts[5]);
                    }
                    if (parts.length >= 7) {
                        c.timestamp = parts[6];
                    }
                    if (parts.length >= 8 && !parts[7].isEmpty()) {
                        c.loadChatMessagesFromString(unescapeCSV(parts[7]));
                    }
                    if (parts[3].equals("Closed")) {
                        c.closed = true;
                    }
                    complaints.add(c);
                }
            }
            System.out.println("Loaded " + complaints.size() + " complaints from CSV");
        } catch (IOException e) {
            System.err.println("Error loading from CSV: " + e.getMessage());
        }
    }
    
    String escapeCSV(String text) {
        if (text == null) return "";
        return text.replace("\"", "\"\"").replace("\n", " ").replace("\r", "");
    }
    
    String unescapeCSV(String text) {
        if (text == null) return "";
        text = text.trim();
        if (text.startsWith("\"") && text.endsWith("\"")) {
            text = text.substring(1, text.length() - 1);
        }
        return text.replace("\"\"", "\"");
    }
    
    String[] parseCSVLine(String line) {
        ArrayList<String> result = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder current = new StringBuilder();
        
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                result.add(current.toString());
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }
        result.add(current.toString());
        
        return result.toArray(new String[0]);
    }

    Panel createHome() {
        Panel p = new Panel(null); p.setBackground(bgLight);
        Label title = new Label("GRIEVANCE PORTAL",Label.CENTER);
        title.setFont(new Font("Arial",Font.BOLD,32)); title.setForeground(primary); title.setBounds(250,80,400,50);
        Label sub = new Label("Your Voice Matters - We're Here to Help",Label.CENTER);
        sub.setFont(new Font("Arial",Font.PLAIN,14)); sub.setBounds(250,135,400,25);
        Panel cards = new Panel(new GridLayout(1,3,20,0)); cards.setBounds(100,220,700,200); cards.setBackground(bgLight);
        cards.add(createCard("STUDENT","Submit & Track Complaints",primary,"stuLogin"));
        cards.add(createCard("RESOLVER","Address & Resolve Issues",accent,"resLogin"));
        cards.add(createCard("ADMIN","Monitor System Performance",secondary,"admLogin"));
        p.add(title); p.add(sub); p.add(cards); return p;
    }

    Panel createCard(String role, String desc, Color c, String target) {
        Panel card = new Panel(null); card.setBackground(Color.WHITE);
        Canvas icon = new Canvas(){public void paint(Graphics g){g.setColor(c); g.fillOval(65,20,50,50);
            g.setColor(Color.WHITE); g.setFont(new Font("Arial",Font.BOLD,24)); g.drawString(role.substring(0,1),83,53);}};
        icon.setBounds(0,0,180,90);
        Label l1 = new Label(role,Label.CENTER); l1.setFont(new Font("Arial",Font.BOLD,16));
        l1.setForeground(c); l1.setBounds(10,90,160,25);
        Label l2 = new Label(desc,Label.CENTER); l2.setFont(new Font("Arial",Font.PLAIN,11)); l2.setBounds(10,118,160,30);
        Button btn = new Button("ACCESS"); btn.setBackground(c); btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial",Font.BOLD,12)); btn.setBounds(40,155,100,32);
        btn.addActionListener(e->cl.show(main,target));
        card.add(icon); card.add(l1); card.add(l2); card.add(btn); return card;
    }

    Panel createLogin(String title, String role, String next) {
        Panel p = new Panel(null); p.setBackground(bgLight);
        Button back = new Button("Back"); back.setBackground(Color.GRAY); back.setForeground(Color.WHITE);
        back.setBounds(30,30,90,30); back.addActionListener(e->cl.show(main,"home"));
        Panel card = new Panel(null); card.setBackground(Color.WHITE); card.setBounds(300,120,300,320);
        Label t = new Label(title,Label.CENTER); t.setFont(new Font("Arial",Font.BOLD,22));
        t.setForeground(primary); t.setBounds(50,30,200,30);
        TextField userF = new TextField(); userF.setBounds(30,112,240,30);
        TextField passF = new TextField(); passF.setEchoChar('*'); passF.setBounds(30,177,240,30);
        Label msg = new Label("",Label.CENTER); msg.setForeground(danger); msg.setBounds(30,215,240,20);
        Button login = new Button("LOGIN"); login.setBackground(primary); login.setForeground(Color.WHITE);
        login.setBounds(75,245,150,38);
        login.addActionListener(e->{
            String u=userF.getText(), pw=passF.getText(); boolean ok=false;
            if(role.equals("Student")&&students.containsKey(u)&&students.get(u).equals(pw)){user=u;ok=true;}
            else if(role.equals("Resolver")&&resolvers.containsKey(u)&&resolvers.get(u).equals(pw)){user=u;ok=true;}
            else if(role.equals("Admin")&&admins.containsKey(u)&&admins.get(u).equals(pw)){user=u;ok=true;}
            if(ok){cl.show(main,next);userF.setText("");passF.setText("");msg.setText("");}else msg.setText("Invalid!");
        });
        card.add(t); card.add(new Label("User ID"){{setBounds(30,90,240,20);}}); card.add(userF);
        card.add(new Label("Password"){{setBounds(30,155,240,20);}}); card.add(passF); card.add(msg); card.add(login);
        p.add(back); p.add(card); return p;
    }

    Panel createStudentDash() {
        Panel p = new Panel(null); p.setBackground(bgLight);
        Panel hdr = new Panel(null); hdr.setBackground(primary); hdr.setBounds(0,0,900,70);
        Label t = new Label("Student Dashboard"); t.setForeground(Color.WHITE);
        t.setFont(new Font("Arial",Font.BOLD,20)); t.setBounds(30,20,400,30);
        Button out = new Button("Logout"); out.setBackground(danger); out.setForeground(Color.WHITE);
        out.setBounds(760,20,100,30); out.addActionListener(e->cl.show(main,"home"));
        hdr.add(t); hdr.add(out);
        
        TextArea txt = new TextArea("",3,40,TextArea.SCROLLBARS_VERTICAL_ONLY); txt.setBounds(40,90,600,70);
        
        Choice priority = new Choice();
        priority.add("Low"); priority.add("Medium"); priority.add("High"); priority.add("Critical");
        priority.setBounds(650,90,210,25);
        Label priLabel = new Label("Priority:"); priLabel.setBounds(650,70,100,20);
        
        Button submit = new Button("Submit"); submit.setBackground(success); submit.setForeground(Color.WHITE);
        submit.setBounds(40,170,150,35); 
        Label msg = new Label(""); msg.setBounds(200,173,300,30);
        
        java.awt.List complaintList = new java.awt.List(5); complaintList.setBounds(40,220,400,140);
        TextArea detailView = new TextArea("",6,40); detailView.setEditable(false); detailView.setBounds(450,220,410,140);
        
        TextArea chatArea = new TextArea("",5,40); chatArea.setEditable(false); chatArea.setBounds(40,375,600,100);
        TextField chatInput = new TextField(); chatInput.setBounds(40,485,520,30);
        Button sendChat = new Button("Send"); sendChat.setBackground(primary); sendChat.setForeground(Color.WHITE);
        sendChat.setBounds(570,485,70,30);
        
        Button closeBtn = new Button("Close Issue"); closeBtn.setBackground(danger); closeBtn.setForeground(Color.WHITE);
        closeBtn.setBounds(650,375,210,35);
        
        Button ref = new Button("Refresh"); ref.setBackground(primary); ref.setForeground(Color.WHITE);
        ref.setBounds(650,420,210,35);
        
        ActionListener loadComplaints = e->{
            complaintList.removeAll();
            for(int i=0; i<complaints.size(); i++){
                Complaint c = complaints.get(i);
                if(c.stu.equals(user)){
                    String status = c.closed ? "[CLOSED]" : (c.rep==null?"[PENDING]":"[RESOLVED]");
                    complaintList.add(status+" ["+c.priority+"] "+
                        (c.txt.length()>30?c.txt.substring(0,30)+"...":c.txt));
                }
            }
            if(complaintList.getItemCount() > 0) {
                complaintList.select(0);
                updateDetailView(complaintList, detailView, chatArea);
            }
        };
        
        complaintList.addItemListener(e->{
            updateDetailView(complaintList, detailView, chatArea);
        });
        
        submit.addActionListener(e->{
            String s=txt.getText().trim();
            if(s.length()>0){
                Complaint c = new Complaint(user,s);
                c.priority = priority.getSelectedItem();
                complaints.add(c);
                saveComplaintsToCSV();
                txt.setText("");
                msg.setText("Submitted & Saved!");
                loadComplaints.actionPerformed(null);
            }
        });
        
        sendChat.addActionListener(e->{
            int idx = getComplaintIndex(complaintList);
            String chatMsg = chatInput.getText().trim();
            if(idx >= 0 && chatMsg.length() > 0){
                complaints.get(idx).addChatMessage("Student", chatMsg);
                saveComplaintsToCSV();
                chatInput.setText("");
                updateDetailView(complaintList, detailView, chatArea);
            }
        });
        
        closeBtn.addActionListener(e->{
            int idx = getComplaintIndex(complaintList);
            if(idx >= 0 && complaints.get(idx).rep != null){
                complaints.get(idx).closed = true;
                saveComplaintsToCSV();
                loadComplaints.actionPerformed(null);
                detailView.setText("Issue closed successfully!");
            }
        });
        
        ref.addActionListener(loadComplaints);
        loadComplaints.actionPerformed(null);
        
        p.add(hdr); p.add(priLabel); p.add(priority); p.add(txt); p.add(submit); p.add(msg); 
        p.add(complaintList); p.add(detailView); p.add(chatArea); p.add(chatInput); 
        p.add(sendChat); p.add(closeBtn); p.add(ref); 
        return p;
    }
    
    void updateDetailView(java.awt.List list, TextArea detail, TextArea chat) {
        int idx = getComplaintIndex(list);
        if(idx >= 0){
            Complaint c = complaints.get(idx);
            String status = c.closed ? "CLOSED" : (c.rep==null?"PENDING":"RESOLVED");
            detail.setText("STATUS: "+status+"\nPRIORITY: "+c.priority+"\n\nCOMPLAINT:\n"+c.txt+
                (c.rep!=null?"\n\nREPLY:\n"+c.rep:""));
            chat.setText(c.getChatHistory());
        }
    }
    
    int getComplaintIndex(java.awt.List list) {
        int selected = list.getSelectedIndex();
        if(selected < 0) return -1;
        int count = 0;
        for(int i=0; i<complaints.size(); i++){
            if(complaints.get(i).stu.equals(user)){
                if(count == selected) return i;
                count++;
            }
        }
        return -1;
    }

    Panel createResolverDash() {
        Panel p = new Panel(null); p.setBackground(bgLight);
        Panel hdr = new Panel(null); hdr.setBackground(accent); hdr.setBounds(0,0,900,70);
        Label t = new Label("Resolver Dashboard"); t.setForeground(Color.WHITE);
        t.setFont(new Font("Arial",Font.BOLD,20)); t.setBounds(30,20,400,30);
        Button out = new Button("Logout"); out.setBackground(danger); out.setForeground(Color.WHITE);
        out.setBounds(760,20,100,30); out.addActionListener(e->cl.show(main,"home")); hdr.add(t); hdr.add(out);
        
        Label lblList = new Label("Complaints List:"); lblList.setBounds(40,85,200,25);
        java.awt.List lst = new java.awt.List(8); lst.setBounds(40,110,820,140);
        
        Label lblDet = new Label("Complaint Details:"); lblDet.setBounds(40,260,200,25);
        TextArea det = new TextArea("",3,40); det.setEditable(false); det.setBounds(40,285,820,60);
        
        Label lblChat = new Label("Chat History:"); lblChat.setBounds(40,355,200,25);
        TextArea chatArea = new TextArea("",3,40); chatArea.setEditable(false); chatArea.setBounds(40,380,600,60);
        TextField chatInput = new TextField(); chatInput.setBounds(40,450,520,30);
        Button sendChat = new Button("Send"); sendChat.setBackground(primary); sendChat.setForeground(Color.WHITE);
        sendChat.setBounds(570,450,70,30);
        
        Label lblRep = new Label("Your Reply:"); lblRep.setBounds(650,355,200,25);
        TextArea rep = new TextArea("",3,40); rep.setBounds(650,380,210,100);
        
        Button sub = new Button("Submit Reply"); sub.setBackground(success); sub.setForeground(Color.WHITE);
        sub.setBounds(40,495,150,35);
        Button ref = new Button("Refresh"); ref.setBackground(primary); ref.setForeground(Color.WHITE);
        ref.setBounds(210,495,120,35);
        
        ActionListener load = e->{
            lst.removeAll();
            if(complaints.isEmpty()){
                lst.add("No complaints yet");
            } else {
                for(int i=0;i<complaints.size();i++){
                    Complaint c=complaints.get(i);
                    String status = c.closed ? "[CLOSED]" : (c.rep==null?"[PENDING]":"[RESOLVED]");
                    lst.add(status+" ["+c.priority+"] Student "+c.stu+": "+
                        (c.txt.length()>40?c.txt.substring(0,40)+"...":c.txt));
                }
            }
            if(complaints.size() > 0) {
                lst.select(0);
                updateResolverView(lst, det, rep, chatArea);
            }
        };
        
        lst.addItemListener(e->{
            updateResolverView(lst, det, rep, chatArea);
        });
        
        sendChat.addActionListener(e->{
            int i=lst.getSelectedIndex();
            String chatMsg = chatInput.getText().trim();
            if(i>=0 && i<complaints.size() && chatMsg.length()>0){
                complaints.get(i).addChatMessage("Resolver", chatMsg);
                saveComplaintsToCSV();
                chatInput.setText("");
                updateResolverView(lst, det, rep, chatArea);
            }
        });
        
        sub.addActionListener(e->{
            int i=lst.getSelectedIndex();
            if(i>=0&&i<complaints.size()&&rep.getText().trim().length()>0){
                complaints.get(i).rep=rep.getText().trim();
                saveComplaintsToCSV();
                rep.setText("");
                det.setText("Reply sent & saved!");
                load.actionPerformed(null);
            }
        });
        
        ref.addActionListener(load); 
        load.actionPerformed(null);
        
        p.add(hdr); p.add(lblList); p.add(lst); p.add(lblDet); p.add(det); 
        p.add(lblChat); p.add(chatArea); p.add(chatInput); p.add(sendChat);
        p.add(lblRep); p.add(rep); p.add(sub); p.add(ref); 
        return p;
    }
    
    void updateResolverView(java.awt.List lst, TextArea det, TextArea rep, TextArea chat) {
        int i=lst.getSelectedIndex();
        if(i>=0&&i<complaints.size()){
            Complaint c=complaints.get(i);
            String status = c.closed ? "CLOSED" : (c.rep==null?"PENDING":"RESOLVED");
            det.setText("Student: "+c.stu+" | Status: "+status+" | Priority: "+c.priority+"\n\n"+c.txt); 
            rep.setText(c.rep==null?"":c.rep);
            chat.setText(c.getChatHistory());
        }
    }

    Panel createAdminDash() {
        Panel p = new Panel(null); p.setBackground(bgLight);
        Panel hdr = new Panel(null); hdr.setBackground(secondary); hdr.setBounds(0,0,900,70);
        Label t = new Label("Admin Dashboard"); t.setForeground(Color.WHITE);
        t.setFont(new Font("Arial",Font.BOLD,20)); t.setBounds(30,20,400,30);
        Button out = new Button("Logout"); out.setBackground(danger); out.setForeground(Color.WHITE);
        out.setBounds(760,20,100,30); out.addActionListener(e->cl.show(main,"home")); hdr.add(t); hdr.add(out);
        Panel stats = new Panel(new GridLayout(1,3,20,0)); stats.setBounds(40,90,820,100); stats.setBackground(bgLight);
        Panel c1 = new Panel(null); c1.setBackground(Color.WHITE); Label v1 = new Label("0",Label.CENTER);
        v1.setFont(new Font("Arial",Font.BOLD,32)); v1.setBounds(10,45,240,40); c1.add(v1);
        c1.add(new Label("Total",Label.CENTER){{setBounds(10,20,240,20);}});
        Panel c2 = new Panel(null); c2.setBackground(Color.WHITE); Label v2 = new Label("0",Label.CENTER);
        v2.setFont(new Font("Arial",Font.BOLD,32)); v2.setBounds(10,45,240,40); c2.add(v2);
        c2.add(new Label("Resolved",Label.CENTER){{setBounds(10,20,240,20);}});
        Panel c3 = new Panel(null); c3.setBackground(Color.WHITE); Label v3 = new Label("0",Label.CENTER);
        v3.setFont(new Font("Arial",Font.BOLD,32)); v3.setBounds(10,45,240,40); c3.add(v3);
        c3.add(new Label("Pending",Label.CENTER){{setBounds(10,20,240,20);}});
        stats.add(c1); stats.add(c2); stats.add(c3);
        TextArea view = new TextArea("",12,40); view.setEditable(false); view.setBounds(40,240,820,280);
        Button ref = new Button("Refresh"); ref.setBackground(primary); ref.setForeground(Color.WHITE);
        ref.setBounds(40,530,150,35);
        ref.addActionListener(e->{int res=0; for(Complaint co:complaints)if(co.rep!=null)res++;
            v1.setText(String.valueOf(complaints.size())); v2.setText(String.valueOf(res));
            v3.setText(String.valueOf(complaints.size()-res)); StringBuilder sb=new StringBuilder();
            for(int i=0;i<complaints.size();i++){Complaint co=complaints.get(i);
                String status = co.closed ? "CLOSED" : (co.rep==null?"PENDING":"RESOLVED");
                sb.append("== #").append(i+1).append(" | Student: ").append(co.stu).append(" | ")
                    .append(status).append(" | Priority: ").append(co.priority).append(" ==\n").append(co.txt);
                if(co.rep!=null)sb.append("\nReply: ").append(co.rep); sb.append("\n\n");}
            view.setText(complaints.isEmpty()?"No complaints":sb.toString());});
        p.add(hdr); p.add(stats); p.add(view); p.add(ref); return p;
    }

    public static void main(String[] args){new ModernGrievancePortal();}
}

class Complaint{
    String stu,txt,rep,timestamp,priority; 
    boolean closed;
    ArrayList<ChatMessage> chatMessages;
    
    Complaint(String s,String t){
        stu=s;
        txt=t;
        rep=null;
        priority="Medium";
        closed=false;
        chatMessages = new ArrayList<>();
        timestamp=new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date());
    }
    
    void addChatMessage(String sender, String message) {
        chatMessages.add(new ChatMessage(sender, message));
    }
    
    String getChatHistory() {
        if(chatMessages.isEmpty()) return "No chat messages yet";
        StringBuilder sb = new StringBuilder();
        for(ChatMessage msg : chatMessages) {
            sb.append("[").append(msg.sender).append(" - ").append(msg.timestamp).append("]\n");
            sb.append(msg.message).append("\n\n");
        }
        return sb.toString();
    }
    
    String getChatMessagesAsString() {
        StringBuilder sb = new StringBuilder();
        for(ChatMessage msg : chatMessages) {
            sb.append(msg.sender).append("|").append(msg.timestamp).append("|").append(msg.message).append(";;");
        }
        return sb.toString();
    }
    
    void loadChatMessagesFromString(String data) {
        if(data == null || data.isEmpty()) return;
        String[] messages = data.split(";;");
        for(String msg : messages) {
            String[] parts = msg.split("\\|", 3);
            if(parts.length == 3) {
                ChatMessage cm = new ChatMessage(parts[0], parts[2]);
                cm.timestamp = parts[1];
                chatMessages.add(cm);
            }
        }
    }
}

class ChatMessage {
    String sender, message, timestamp;
    
    ChatMessage(String sender, String message) {
        this.sender = sender;
        this.message = message;
        this.timestamp = new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date());
    }
}