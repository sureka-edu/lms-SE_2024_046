package lms.service;

import lms.model.LibraryItem;
import lms.model.Member;
import lms.ItemNotAvailableException;
import lms.ItemNotBorrowedException;
import lms.BorrowLimitExceededException;
import lms.MemberNotFoundException;
import lms.model.Book;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Library {
    private final Repository<LibraryItem> items=new Repository<>(LibraryItem::getId);
    private final Repository<Member> members=new Repository<>(Member::getMemberId);
    private final Map<LibraryItem, Member> borrowedItems;
    public Library(){
        borrowedItems = new HashMap<>();
    }
    public void addItem(LibraryItem item) {
        items.add(item);
    }
    public void addMember(Member member) {
        members.add(member);
    }
    public List<LibraryItem> getItems() {
        return items.findAll();
    }
    public List<Member> getMembers() {
        return members.findAll();
    }
    public boolean hasItem(String id) {
        return items.exists(id);
    }
    public List<String> borrowedBookTitles(){
    return items.findAll()
            .stream()
            .filter(item -> item instanceof Book)
            .filter(LibraryItem::isBorrowed)
            .map(LibraryItem::getTitle)
            .sorted(String.CASE_INSENSITIVE_ORDER)
            .collect(Collectors.toList());
    }
    public Member findMember(String id) throws MemberNotFoundException {
        return members.findById(id).orElseThrow(()->new MemberNotFoundException("Member not found: "+id));
    }
    public void borrowItem(LibraryItem item, Member member)throws ItemNotAvailableException, BorrowLimitExceededException {
        if (item.isBorrowed()) {
            throw new ItemNotAvailableException("This item is already borrowed");
        }
        if (member.getBorrowedCount() >= member.getMaxBorrowLimit()) {
            throw new BorrowLimitExceededException("Member has reached the borrowing limit");
        }
        item.setBorrowed(true);
        item.setBorrower(member);
        member.setBorrowedCount(member.getBorrowedCount() + 1);
        borrowedItems.put(item, member);
    }
    public void returnItem(LibraryItem item)throws ItemNotBorrowedException {
        if (!item.isBorrowed()) {
            throw new ItemNotBorrowedException("This item has not been borrowed");
        }
        Member member = borrowedItems.get(item);
        if(member == null){
            throw new ItemNotBorrowedException("Borrower info not found");
        }
        item.setBorrowed(false);
        item.setBorrower(null);
        member.setBorrowedCount(member.getBorrowedCount() - 1);
        borrowedItems.remove(item);
    }
    public List<LibraryItem> search(String text) {
        String keyword = text.toLowerCase().trim();
        return items.search(item ->item.getTitle().toLowerCase().contains(keyword)|| item.getId().toLowerCase().contains(keyword)
                || (item instanceof Book && ((Book) item).getAuthor().toLowerCase().contains(keyword)));
    }
    public Map<String, Long> loansPerMember() {
        return items.findAll()
                .stream()
                .filter(LibraryItem::isBorrowed)
                .collect(Collectors.groupingBy(item -> item.getBorrower().getName(),TreeMap::new,Collectors.counting()
                ));
    }
    public List<LibraryItem> availableItems(){
        return items.findAll()
                .stream()
                .filter(item -> !item.isBorrowed())
                .sorted((item1, item2)->item1.getTitle().compareToIgnoreCase(item2.getTitle()))
                .collect(Collectors.toList());
    }

}
