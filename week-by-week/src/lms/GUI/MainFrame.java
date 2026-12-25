package lms.GUI;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import lms.service.LibraryController;
import lms.model.LibraryItem;
import lms.dao.LoanDAO;
import lms.service.OverdueChecker;
import lms.ImportWorker;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private LibraryController controller;
    private BooksPanel booksPanel;
    private MembersPanel membersPanel;
    private MagazinePanel magazinePanel;
    private DVDPanel dvdPanel;
    private JLabel statusBar;
    private AddItemPanel addItemPanel;
    private JTextField searchField;
    private JButton importButton;
    private JProgressBar importProgressBar;
    public MainFrame(LibraryController controller){
        this.controller = controller;
        setTitle("Library Management System");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        booksPanel = new BooksPanel(controller);
        membersPanel = new MembersPanel(controller);
        magazinePanel = new MagazinePanel(controller);
        dvdPanel = new DVDPanel(controller);
        addItemPanel = new AddItemPanel(controller, this::refreshTables, this::updateStatus);
        mainPanel.add(new DashboardPanel(cardLayout, mainPanel), "Dashboard");
        mainPanel.add(booksPanel, "Books");
        mainPanel.add(membersPanel, "Members");
        mainPanel.add(magazinePanel, "Magazines");
        mainPanel.add(dvdPanel, "DVDs");
        mainPanel.add(new BorrowPanel(controller,this::refreshTables,this::updateStatus, this::getSelectedItemId), "Borrow");
        mainPanel.add(new ReturnPanel(controller, this::refreshTables, this::updateStatus, this::getSelectedItemId),"Return");
        mainPanel.add(addItemPanel, "AddItem");
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchField = new JTextField(15);
        JButton searchButton = new JButton("Search");
        JButton reportButton = new JButton("Loan Report");
        JButton borrowedBooksButton = new JButton("Borrowed Book Titles");
        JButton newMemberButton = new JButton("New Member");
        JButton historyButton = new JButton("Loan History");
        importButton = new JButton("Import Sample Books");
        importProgressBar = new JProgressBar(0, 100);
        importProgressBar.setStringPainted(true);
        importProgressBar.setValue(0);
        importButton.addActionListener(e -> startImport());
        searchButton.addActionListener(e -> performSearch());
        searchField.addActionListener(e -> performSearch());
        reportButton.addActionListener(e -> showLoanReport());

        borrowedBooksButton.addActionListener(e->{
            List<String> titles = controller.borrowedBookTitles();
            String message;
            if(titles.isEmpty()) {
                message = "No borrowed books.";
            }else{
                message = String.join("\n", titles);
            }
            JOptionPane.showMessageDialog(this,message,"Borrowed Book Titles (Alphabetical Order)",JOptionPane.INFORMATION_MESSAGE);
        });
        newMemberButton.addActionListener(e -> showNewMemberDialog());
        historyButton.addActionListener(e -> showLoanHistory());
        topPanel.add(new JLabel("Search:"));
        topPanel.add(searchField);
        topPanel.add(searchButton);
        topPanel.add(reportButton);
        topPanel.add(borrowedBooksButton);
        topPanel.add(newMemberButton);
        topPanel.add(historyButton);
        topPanel.add(importButton);
        topPanel.add(importProgressBar);
        JPanel northPanel = new JPanel();
        northPanel.setLayout(new BorderLayout());
        northPanel.add(topPanel, BorderLayout.NORTH);
        JPanel importPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        importPanel.add(importButton);
        importPanel.add(importProgressBar);
        northPanel.add(importPanel, BorderLayout.SOUTH);
        add(northPanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
        statusBar = new JLabel("Library Management System");
        statusBar.setBorder(BorderFactory.createEtchedBorder());
        add(statusBar, BorderLayout.SOUTH);
        cardLayout.show(mainPanel, "Dashboard");
        setVisible(true);
        startOverdueChecker();
    }
    private void startOverdueChecker() {
        Thread overdueThread = new Thread(
                new OverdueChecker(controller,30_000,count->SwingUtilities.invokeLater(()->statusBar.setText("Overdue (>14 days): "+count))), "overdue-checker"
        );
        overdueThread.setDaemon(true);
        overdueThread.start();
    }
    private void startImport(){
        importButton.setEnabled(false);
        importProgressBar.setValue(0);
        ImportWorker worker = new ImportWorker(controller,()->{
            importButton.setEnabled(true);
            refreshTables();
            JOptionPane.showMessageDialog(this,"Sample book import completed.","Import Complete",JOptionPane.INFORMATION_MESSAGE);
        });
        worker.addPropertyChangeListener(event->{
            if("progress".equals(event.getPropertyName())){
                importProgressBar.setValue((Integer) event.getNewValue());
            }
        });
        worker.execute();
    }
    private void performSearch() {
        String keyword = searchField.getText();
        List<LibraryItem> results = controller.search(keyword);
        booksPanel.refreshTable(results);
        magazinePanel.refreshTable(results);
        dvdPanel.refreshTable(results);
        updateStatus("Search completed. Matching items: " + results.size());
    }
    private void showLoanReport() {
        String report = controller.loanReport();
        JOptionPane.showMessageDialog(this,report,"Loan Report",JOptionPane.INFORMATION_MESSAGE
        );
    }
    private void showNewMemberDialog() {
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        String[] types = {"STUDENT", "STAFF"};
        JComboBox<String> typeBox = new JComboBox<>(types);
        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        panel.add(new JLabel("Member ID:"));
        panel.add(idField);
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Member Type:"));
        panel.add(typeBox);
        int result = JOptionPane.showConfirmDialog(this,panel,"Register New Member",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION){
            try{
                String id = idField.getText().trim();
                String name = nameField.getText().trim();
                String type = (String) typeBox.getSelectedItem();
                if(id.isEmpty() || name.isEmpty()){
                    JOptionPane.showMessageDialog(this, "Please enter all details.");
                    return;
                }
                controller.addMember(type,id,name);
                refreshTables();
                JOptionPane.showMessageDialog(this, "Member registered successfully.");
            }catch(RuntimeException ex){
                JOptionPane.showMessageDialog(
                        this,
                        ex.getMessage(),
                        "Registration Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }
    private void showLoanHistory(){
        try{
            List<LoanDAO.LoanHistory> history=controller.loanHistory();
            String[] columns = {"Item Title","Member Name","Borrowed At","Returned At"};
            DefaultTableModel model = new DefaultTableModel(columns,0){
                        @Override
                        public boolean isCellEditable(int row, int column){
                            return false;
                        }
                    };
            for(LoanDAO.LoanHistory loan : history){
                String returnedAt = loan.returnedAt();
                if (returnedAt == null) {
                    returnedAt = "On Loan";
                }
                model.addRow(new Object[]{
                        loan.itemTitle(),
                        loan.memberName(),
                        loan.borrowedAt(),
                        returnedAt
                });
            }
            JTable table = new JTable(model);
            JScrollPane scrollPane = new JScrollPane(table);
            scrollPane.setPreferredSize(new Dimension(650, 300));
            JOptionPane.showMessageDialog(
                    this,
                    scrollPane,
                    "Loan History",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }catch(RuntimeException ex){
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Loan History Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
    public String getSelectedItemId(){
        String bookId = booksPanel.getSelectedItemId();
        if (bookId != null) {
            return bookId;
        }
        String magazineId = magazinePanel.getSelectedItemId();
        if (magazineId != null) {
            return magazineId;
        }
        String dvdId = dvdPanel.getSelectedItemId();
        if (dvdId != null) {
            return dvdId;
        }
        return null;
    }
    public void refreshTables() {
        performSearch();
        membersPanel.refreshTable();
    }
    public void updateStatus(String message) {
        statusBar.setText(message);
    }
}
