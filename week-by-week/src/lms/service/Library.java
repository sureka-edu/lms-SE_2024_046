package lms.service;

import lms.model.LibraryItem;
import lms.model.Member;
import lms.ItemNotAvailableException;
import lms.ItemNotBorrowedException;
import lms.BorrowLimitExceededException;
import lms.MemberNotFoundException;

import java.util.List;
import java.util.HashMap;
import java.util.Map;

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
}
