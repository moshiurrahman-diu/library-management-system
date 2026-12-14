package ui;

import model.*;
import service.LibraryService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class LibraryManagementGUI extends JFrame {
    private final LibraryService service = new LibraryService();
    private final DefaultTableModel bookModel = new DefaultTableModel(new String[]{"Book ID","Title","Author","Category","Total","Available"},0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final DefaultTableModel memberModel = new DefaultTableModel(new String[]{"Member ID","Name","Email","Type","Borrow limit"},0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final DefaultTableModel loanModel = new DefaultTableModel(new String[]{"Loan ID","Book ID","Member ID","Issue date","Return date","Status"},0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTextField bookId = new JTextField(), title = new JTextField(), author = new JTextField(), category = new JTextField(), copies = new JTextField("1");
    private final JTextField memberId = new JTextField(), memberName = new JTextField(), email = new JTextField();
    private final JComboBox<String> memberType = new JComboBox<>(new String[]{"Student","Faculty"});
    private final JTextField issueBookId = new JTextField(), issueMemberId = new JTextField(), returnLoanId = new JTextField();
    private final JTextField search = new JTextField();

    public LibraryManagementGUI() {
        setTitle("Library Management System | Java OOP Project");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 720);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10,10));
        JLabel heading = new JLabel("LIBRARY MANAGEMENT SYSTEM", SwingConstants.CENTER);
        heading.setFont(new Font("SansSerif", Font.BOLD, 25));
        heading.setForeground(new Color(35, 65, 105));
        heading.setBorder(BorderFactory.createEmptyBorder(14,8,8,8));
        add(heading, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Books", buildBooksPanel());
        tabs.addTab("Members", buildMembersPanel());
        tabs.addTab("Issue / Return", buildLoansPanel());
        add(tabs, BorderLayout.CENTER);
        JLabel footer = new JLabel("  Java Swing  |  Encapsulation • Inheritance • Polymorphism • Abstraction");
        footer.setBorder(BorderFactory.createEmptyBorder(7,5,7,5));
        add(footer, BorderLayout.SOUTH);
        refreshAll();
    }

    private JPanel buildBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout(8,8));
        JPanel form = new JPanel(new GridLayout(5,2,8,8));
        form.setBorder(BorderFactory.createTitledBorder("Book information"));
        addField(form,"Book ID",bookId); addField(form,"Title",title); addField(form,"Author",author);
        addField(form,"Category",category); addField(form,"Total copies",copies);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(button("Add book", this::addBook)); actions.add(button("Update selected ID", this::updateBook));
        actions.add(button("Delete by ID", this::deleteBook)); actions.add(button("Clear", this::clearBook));
        JPanel searchBar = new JPanel(new BorderLayout(6,0));
        searchBar.setBorder(BorderFactory.createTitledBorder("Search books by ID, title, author, or category"));
        searchBar.add(search,BorderLayout.CENTER);
        searchBar.add(button("Search",this::searchBooks),BorderLayout.EAST);
        JPanel north = new JPanel(new BorderLayout(4,4));
        north.add(form,BorderLayout.CENTER);
        north.add(actions,BorderLayout.SOUTH);
        JPanel top = new JPanel(new BorderLayout(4,4));
        top.add(north,BorderLayout.CENTER);
        top.add(searchBar,BorderLayout.SOUTH);
        panel.add(top,BorderLayout.NORTH);
        JTable table = new JTable(bookModel); table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int r=table.getSelectedRow(); bookId.setText(String.valueOf(bookModel.getValueAt(r,0)));
                title.setText(String.valueOf(bookModel.getValueAt(r,1))); author.setText(String.valueOf(bookModel.getValueAt(r,2)));
                category.setText(String.valueOf(bookModel.getValueAt(r,3))); copies.setText(String.valueOf(bookModel.getValueAt(r,4)));
            }
        });
        panel.add(new JScrollPane(table),BorderLayout.CENTER);
        return panel;
    }
    private JPanel buildMembersPanel() {
        JPanel panel = new JPanel(new BorderLayout(8,8));
        JPanel form = new JPanel(new GridLayout(4,2,8,8));
        form.setBorder(BorderFactory.createTitledBorder("Member registration"));
        addField(form,"Member ID",memberId); addField(form,"Full name",memberName); addField(form,"Email",email);
        form.add(new JLabel("Member type")); form.add(memberType);
        JPanel top = new JPanel(new BorderLayout()); top.add(form,BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(button("Register member",this::registerMember)); actions.add(button("Clear",() -> {memberId.setText("");memberName.setText("");email.setText("");}));
        top.add(actions,BorderLayout.SOUTH); panel.add(top,BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(memberModel)),BorderLayout.CENTER);
        return panel;
    }
    private JPanel buildLoansPanel() {
        JPanel panel = new JPanel(new BorderLayout(8,8));
        JPanel controls = new JPanel(new GridLayout(1,2,12,8));
        JPanel issue = new JPanel(new GridLayout(3,2,8,8)); issue.setBorder(BorderFactory.createTitledBorder("Issue a book"));
        addField(issue,"Book ID",issueBookId); addField(issue,"Member ID",issueMemberId);
        JButton issueBtn=button("Issue book",this::issueBook); issue.add(new JLabel("")); issue.add(issueBtn);
        JPanel ret = new JPanel(new GridLayout(2,2,8,8)); ret.setBorder(BorderFactory.createTitledBorder("Return a book"));
        addField(ret,"Loan ID",returnLoanId); ret.add(new JLabel("")); ret.add(button("Return book",this::returnBook));
        controls.add(issue); controls.add(ret); panel.add(controls,BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(loanModel)),BorderLayout.CENTER);
        return panel;
    }
    private void addField(JPanel panel,String label,JTextField field) { panel.add(new JLabel(label)); panel.add(field); }
    private JButton button(String label,Runnable action) {
        JButton b=new JButton(label); b.addActionListener(e -> safe(action)); return b;
    }
    private void safe(Runnable action) {
        try { action.run(); refreshAll(); }
        catch (RuntimeException ex) { JOptionPane.showMessageDialog(this,ex.getMessage(),"Please check",JOptionPane.WARNING_MESSAGE); }
    }
    private int parseCopies() {
        try { int n=Integer.parseInt(copies.getText().trim()); if(n<1) throw new NumberFormatException(); return n; }
        catch(NumberFormatException ex) { throw new IllegalArgumentException("Total copies must be a whole number greater than zero."); }
    }
    private void searchBooks() {
        String query = search.getText().trim();
        if (query.isEmpty()) { refreshAll(); return; }
        bookModel.setRowCount(0);
        for (Book b : service.searchBooks(query))
            bookModel.addRow(new Object[]{b.getBookId(),b.getTitle(),b.getAuthor(),b.getCategory(),b.getTotalCopies(),b.getAvailableCopies()});
        if (bookModel.getRowCount() == 0) message("No matching books were found.");
    }
    private void addBook() { service.addBook(new Book(bookId.getText(),title.getText(),author.getText(),category.getText(),parseCopies())); clearBook(); message("Book added successfully."); }
    private void updateBook() { service.updateBook(bookId.getText(),title.getText(),author.getText(),category.getText(),parseCopies()); message("Book updated successfully."); }
    private void deleteBook() { service.deleteBook(bookId.getText()); clearBook(); message("Book deleted successfully."); }
    private void clearBook() { bookId.setText("");title.setText("");author.setText("");category.setText("");copies.setText("1"); }
    private void registerMember() {
        LibraryUser user = "Student".equals(memberType.getSelectedItem())
            ? new StudentMember(memberId.getText(),memberName.getText(),email.getText())
            : new FacultyMember(memberId.getText(),memberName.getText(),email.getText());
        service.registerUser(user); message("Member registered successfully.");
        memberId.setText("");memberName.setText("");email.setText("");
    }
    private void issueBook() { service.issueBook(issueBookId.getText(),issueMemberId.getText()); message("Book issued successfully."); issueBookId.setText("");issueMemberId.setText(""); }
    private void returnBook() { service.returnBook(returnLoanId.getText()); message("Book returned successfully."); returnLoanId.setText(""); }
    private void message(String text) { JOptionPane.showMessageDialog(this,text,"Library Management System",JOptionPane.INFORMATION_MESSAGE); }
    private void refreshAll() {
        bookModel.setRowCount(0);
        for(Book b:service.getBooks()) bookModel.addRow(new Object[]{b.getBookId(),b.getTitle(),b.getAuthor(),b.getCategory(),b.getTotalCopies(),b.getAvailableCopies()});
        memberModel.setRowCount(0);
        for(LibraryUser u:service.getUsers()) memberModel.addRow(new Object[]{u.getMemberId(),u.getName(),u.getEmail(),u.getMemberType(),u.getBorrowingLimit()});
        loanModel.setRowCount(0);
        for(Loan l:service.getLoans()) loanModel.addRow(new Object[]{l.getLoanId(),l.getBookId(),l.getMemberId(),l.getIssueDate(),l.getReturnDate()==null?"—":l.getReturnDate(),l.isActive()?"Issued":"Returned"});
    }
}
