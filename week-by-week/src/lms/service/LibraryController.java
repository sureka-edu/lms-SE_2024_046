package lms.service;

import lms.model.LibraryItem;
import lms.model.Member;
import lms.model.Book;
import lms.model.DVD;
import lms.model.Magazine;
import lms.model.Student;
import lms.model.Staff;
import lms.dao.ItemDAO;
import lms.dao.MemberDAO;
import lms.dao.LoanDAO;
import lms.ItemNotAvailableException;
import lms.ItemNotBorrowedException;
import lms.BorrowLimitExceededException;
import lms.MemberNotFoundException;
import lms.exception.DataAccessException;
import java.util.List;
import java.util.Map;

public class LibraryController{
    private final Library library;
    private final ItemDAO itemDAO;
    private final MemberDAO memberDAO;
    private final LoanDAO loanDAO;
    public LibraryController(Library library,ItemDAO itemDAO,MemberDAO memberDAO,LoanDAO loanDAO){
        this.library = library;
        this.itemDAO = itemDAO;
        this.memberDAO = memberDAO;
        this.loanDAO = loanDAO;
    }
    public synchronized void loadFromDatabase(){
        List<LibraryItem> items = itemDAO.findAll();
        for (LibraryItem item : items) {
            library.addItem(item);
        }
        List<Member> members = memberDAO.findAll();
        for (Member member : members){
            library.addMember(member);
        }
        List<LoanDAO.OpenLoan> openLoans = loanDAO.findOpenLoans();
        for(LoanDAO.OpenLoan loan : openLoans){
            LibraryItem item = library.getItems().stream()
                    .filter(i -> i.getId().equals(loan.itemId()))
                    .findFirst()
                    .orElseThrow(()->new IllegalArgumentException("Item not found: " + loan.itemId()));
            Member member;
            try{
                member = library.findMember(loan.memberId());
            }catch (MemberNotFoundException e) {
                throw new IllegalStateException("Member not found while restoring loan: " + loan.memberId(), e);
            }
            try{
                library.borrowItem(item, member);
            }catch(ItemNotAvailableException | BorrowLimitExceededException e) {
                throw new IllegalStateException("Could not restore loan", e);
            }
        }
    }
    public List<LibraryItem> getItems(){
        return library.getItems();
    }
    public synchronized boolean hasItem(String id){
        return library.hasItem(id);
    }
    public List<Member> getMembers() {
        return library.getMembers();
    }
    public synchronized void addMember(Member member) {
        memberDAO.insert(member);
        library.addMember(member);
    }
    public synchronized void addMember(String type,String id,String name){
        Member member;
        switch(type.toUpperCase()){
            case "STUDENT":
                member = new Student(id, name);
                break;
            case "STAFF":
                member = new Staff(id, name);
                break;
            default:
                throw new IllegalArgumentException("Invalid member type");
        }
        addMember(member);
    }
    public List<LibraryItem> search(String text) {
        if (text == null || text.trim().isEmpty()) {
            return library.getItems();
        }
        return library.search(text);
    }
    public String loanReport() {
        StringBuilder report = new StringBuilder();
        report.append("Items currently on loan:\n");
        Map<String, Long> loans = library.loansPerMember();
        if(loans.isEmpty()) {
            report.append("No items are currently on loan.\n");
        }else{
            loans.forEach((name,count)->
                    report.append(name)
                            .append(": ")
                            .append(count)
                            .append("\n")
            );
        }
        int availableCount = library.availableItems().size();
        report.append("\nAvailable: ").append(availableCount);
        return report.toString();
    }
    public List<String> borrowedBookTitles() {
        return library.borrowedBookTitles();
    }
    public synchronized void addItem(String type, String id, String title, String detail) {
        if(library.hasItem(id)){
            throw new IllegalArgumentException("Item ID already exists");
        }
        LibraryItem item;
        switch(type){
            case "Book":
                item = new Book(id, title, detail);
                break;
            case "DVD":
                try{
                    int duration = Integer.parseInt(detail);
                    item = new DVD(id, title, duration);
                }catch(NumberFormatException e){
                    throw new IllegalArgumentException("Duration must be a whole number");
                }
                break;
            case "Magazine":
                try{
                    int issueNumber = Integer.parseInt(detail);
                    item = new Magazine(id, title, issueNumber);
                }catch(NumberFormatException e) {
                    throw new IllegalArgumentException("Issue number must be a whole number");
                }
                break;
            default:
                throw new IllegalArgumentException("Invalid item type");
        }
        itemDAO.insert(item);
        library.addItem(item);
    }
    private LibraryItem findItem(String itemId){
        return library.getItems().stream()
                .filter(item->item.getId().equalsIgnoreCase(itemId))
                .findFirst()
                .orElseThrow(()->
                        new IllegalArgumentException("Item not found: " + itemId));
    }
    public synchronized void borrow(String itemId, String memberId)
            throws ItemNotAvailableException, MemberNotFoundException {
        LibraryItem selectedItem = findItem(itemId);
        Member selectedMember = library.findMember(memberId);
        try{
            library.borrowItem(selectedItem, selectedMember);
        }catch(BorrowLimitExceededException e){
            throw new ItemNotAvailableException(e.getMessage());
        }
        try{
            loanDAO.recordLoan(itemId, memberId);
        }catch(DataAccessException e){
            try{
                library.returnItem(selectedItem);
            }catch(ItemNotBorrowedException rollbackError){
                e.addSuppressed(rollbackError);
            }
            throw e;
        }
    }
    public synchronized void giveBack(String itemId) throws ItemNotAvailableException {
        LibraryItem selectedItem = findItem(itemId);
        Member previousBorrower = selectedItem.getBorrower();
        try{
            library.returnItem(selectedItem);
        }catch(ItemNotBorrowedException e) {
            throw new ItemNotAvailableException(e.getMessage());
        }
        try{
            loanDAO.recordReturn(itemId);
        }catch(DataAccessException e) {
            try{
                library.borrowItem(selectedItem, previousBorrower);
            }catch(ItemNotAvailableException | BorrowLimitExceededException rollbackError) {
                e.addSuppressed(rollbackError);
            }
            throw e;
        }
    }
    public List<LoanDAO.LoanHistory> loanHistory() {
        return loanDAO.history();
    }
    public int countOverdue(int days) {
        return loanDAO.countOverdue(days);
    }
}
