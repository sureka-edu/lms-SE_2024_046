package lms.service;

import lms.model.LibraryItem;
import lms.model.Member;
import lms.model.Book;
import lms.model.DVD;
import lms.model.Magazine;
import lms.ItemNotAvailableException;
import lms.ItemNotBorrowedException;
import lms.BorrowLimitExceededException;
import lms.MemberNotFoundException;
import java.util.List;
import java.util.Map;

public class LibraryController {
    private final Library library;
    public LibraryController(Library library){
        this.library = library;
    }
    public List<LibraryItem> getItems(){
        return library.getItems();
    }
    public List<Member> getMembers(){
        return library.getMembers();
    }
    public void addMember(Member member){
        library.addMember(member);
    }
    public List<LibraryItem> search(String text){
        if(text == null || text.trim().isEmpty()){
            return library.getItems();
        }
        return library.search(text);
    }
    public String loanReport(){
        StringBuilder report = new StringBuilder();
        report.append("Items currently on loan:\n");
        Map<String, Long> loans=library.loansPerMember();
        if (loans.isEmpty()){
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
    public void addItem(String type,String id,String title,String detail){
        if(library.hasItem(id)){
            throw new IllegalArgumentException("Item ID already exists");
        }
        LibraryItem item;
        switch (type){
            case "Book":
                item=new Book(id,title,detail);
                break;
            case "DVD":
                try{
                    int duration=Integer.parseInt(detail);
                    item=new DVD(id,title,duration);
                }catch(NumberFormatException e){
                    throw new IllegalArgumentException("Duration must be a whole number");
                }
                break;
            case "Magazine":
                try{
                    int issueNumber=Integer.parseInt(detail);
                    item=new Magazine(id,title,issueNumber);
                }catch(NumberFormatException e){
                    throw new IllegalArgumentException("Issue number must be a whole number");
                }
                break;
            default:
                throw new IllegalArgumentException("Invalid item type");
        }
        library.addItem(item);
    }
    public void borrow(String itemId, String memberId)throws ItemNotAvailableException, MemberNotFoundException{
        LibraryItem selectedItem = library.search(itemId)
                .stream()
                .filter(item->item.getId().equalsIgnoreCase(itemId))
                .findFirst()
                .orElse(null);
        if(selectedItem == null){
            throw new ItemNotAvailableException("Item not found");
        }
        Member selectedMember = library.findMember(memberId);
        try{
            library.borrowItem(selectedItem, selectedMember);
        }catch(BorrowLimitExceededException e){
            throw new ItemNotAvailableException(e.getMessage());
        }
    }
    public void giveBack(String itemId)throws ItemNotAvailableException{
        LibraryItem selectedItem=library.search(itemId)
                .stream()
                .filter(item->item.getId().equalsIgnoreCase(itemId))
                .findFirst()
                .orElse(null);
        if(selectedItem == null){
            throw new ItemNotAvailableException("Item not found");
        }
        try{
            library.returnItem(selectedItem);
        }catch (ItemNotBorrowedException e){
            throw new ItemNotAvailableException(e.getMessage());
        }
    }
}
