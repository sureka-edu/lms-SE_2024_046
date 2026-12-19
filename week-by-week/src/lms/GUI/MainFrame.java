package lms.GUI;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import lms.service.LibraryController;
import lms.model.LibraryItem;

public class MainFrame extends JFrame{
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
    public MainFrame(LibraryController controller){
        this.controller = controller;
        setTitle("Library Management System");
        setSize(800,600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        cardLayout=new CardLayout();
        mainPanel=new JPanel(cardLayout);
        booksPanel=new BooksPanel(controller);
        membersPanel=new MembersPanel(controller);
        magazinePanel=new MagazinePanel(controller);
        dvdPanel=new DVDPanel(controller);
        addItemPanel=new AddItemPanel(controller,this::refreshTables,this::updateStatus);
        mainPanel.add(new DashboardPanel(cardLayout,mainPanel),"Dashboard");
        mainPanel.add(booksPanel,"Books");
        mainPanel.add(membersPanel,"Members");
        mainPanel.add(magazinePanel,"Magazines");
        mainPanel.add(dvdPanel,"DVDs");
        mainPanel.add(new BorrowPanel(controller,this::refreshTables,this::updateStatus,this::getSelectedItemId),"Borrow");
        mainPanel.add(new ReturnPanel(controller,this::refreshTables,this::updateStatus,this::getSelectedItemId),"Return" );
        mainPanel.add(addItemPanel,"AddItem");
        JPanel topPanel=new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchField=new JTextField(20);
        JButton searchButton=new JButton("Search");
        JButton reportButton=new JButton("Loan Report");
        JButton borrowedBooksButton = new JButton("Borrowed Book Titles");
        borrowedBooksButton.addActionListener(e->{
            List<String> titles=controller.borrowedBookTitles();
            String message;
            if(titles.isEmpty()){
                message="No borrowed books.";
            }else{
                message=String.join("\n",titles);
            }
            JOptionPane.showMessageDialog(
                    this,message,"Borrowed Book Titles (Alphabetical Order)",JOptionPane.INFORMATION_MESSAGE
            );
        });
        searchButton.addActionListener(e->performSearch());
        searchField.addActionListener(e->performSearch());
        reportButton.addActionListener(e->showLoanReport());
        topPanel.add(new JLabel("Search:"));
        topPanel.add(searchField);
        topPanel.add(searchButton);
        topPanel.add(reportButton);
        topPanel.add(borrowedBooksButton);
        add(topPanel,BorderLayout.NORTH);
        add(mainPanel,BorderLayout.CENTER);
        statusBar=new JLabel("Library Management System");
        statusBar.setBorder(BorderFactory.createEtchedBorder());
        add(statusBar,BorderLayout.SOUTH);
        cardLayout.show(mainPanel, "Dashboard");
        setVisible(true);
    }
    private void performSearch(){
        String keyword = searchField.getText();
        List<LibraryItem> results = controller.search(keyword);
        booksPanel.refreshTable(results);
        magazinePanel.refreshTable(results);
        dvdPanel.refreshTable(results);
        updateStatus("Search completed. Matching items: "+results.size());
    }
    private void showLoanReport(){
        String report=controller.loanReport();
        JOptionPane.showMessageDialog(this,report,"Loan Report",JOptionPane.INFORMATION_MESSAGE);
    }
    public String getSelectedItemId() {
        String bookId = booksPanel.getSelectedItemId();
        if (bookId != null) {
            return bookId;
        }
        String magazineId = magazinePanel.getSelectedItemId();
        if (magazineId != null) {
            return magazineId;
        }
        String dvdId = dvdPanel.getSelectedItemId();
        if(dvdId != null){
            return dvdId;
        }
        return null;
    }
    public void refreshTables(){
        performSearch();
        membersPanel.refreshTable();
    }
    public void updateStatus(String message){
        statusBar.setText(message);
    }
}
