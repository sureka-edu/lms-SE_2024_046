package lms.GUI;

import javax.swing.SwingUtilities;
import lms.service.Library;
import lms.service.LibraryController;
import lms.dao.Database;
import lms.dao.ItemDAO;
import lms.dao.MemberDAO;
import lms.dao.LoanDAO;
import lms.model.Book;
import lms.model.Student;
import lms.model.DVD;
import lms.model.Magazine;

public class GuiMain {
    public static void main(String[] args){
        Database.init();
        ItemDAO itemDAO = new ItemDAO();
        MemberDAO memberDAO = new MemberDAO();
        LoanDAO loanDAO = new LoanDAO();
        Library library = new Library();
        LibraryController controller = new LibraryController(library, itemDAO, memberDAO, loanDAO);
        if (itemDAO.findAll().isEmpty()){
            itemDAO.insert(new Book("B001", "Java Programming", "James"));
            itemDAO.insert(new DVD("D001", "Java Tutorial", 120));
            itemDAO.insert(new Magazine("MG001", "IT Monthly", 5));
        }
        if(memberDAO.findAll().isEmpty()){
            memberDAO.insert(new Student("M001", "Nadeesha Perera"));
            memberDAO.insert(new Student("M002", "Amal Fernando"));
        }
        controller.loadFromDatabase();
        SwingUtilities.invokeLater(()->{
            new MainFrame(controller);
        });
    }
}
