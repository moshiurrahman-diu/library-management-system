import model.*;
import service.*;
import java.nio.file.*;

public class LibraryServiceTest {
    public static void main(String[] args) throws Exception {
        Files.deleteIfExists(Paths.get("library-data.ser"));
        LibraryService s = new LibraryService();
        s.addBook(new Book("B101","Clean Code","Robert Martin","Programming",2));
        s.registerUser(new StudentMember("S101","Amina Rahman","amina@example.com"));
        s.registerUser(new FacultyMember("F101","Karim Hasan","karim@example.com"));
        check(s.getBooks().size()==1,"book creation");
        s.issueBook("B101","S101");
        check(s.findBook("B101").getAvailableCopies()==1,"issue decreases stock");
        check(s.countActiveLoans("S101")==1,"active loan count");
        String loan=s.getLoans().get(0).getLoanId();
        s.returnBook(loan);
        check(s.findBook("B101").getAvailableCopies()==2,"return restores stock");
        check(!s.getLoans().get(0).isActive(),"loan closed");
        s.updateBook("B101","Clean Code 2","Robert Martin","Programming",3);
        check(s.findBook("B101").getTotalCopies()==3,"book update");
        boolean duplicate=false;
        try { s.addBook(new Book("B101","Duplicate","Author","Other",1)); }
        catch(IllegalArgumentException expected) { duplicate=true; }
        check(duplicate,"duplicate ID rejected");
        boolean invalidEmail=false;
        try { new StudentMember("S102","Bad Email","not-an-email"); }
        catch(IllegalArgumentException expected) { invalidEmail=true; }
        check(invalidEmail,"invalid email rejected");
        boolean noStock=false;
        s.issueBook("B101","S101"); s.issueBook("B101","S101"); s.issueBook("B101","S101");
        try { s.issueBook("B101","S101"); } catch(IllegalStateException expected) { noStock=true; }
        check(noStock,"out-of-stock issue rejected");
        LibraryService reloaded = new LibraryService();
        check(reloaded.findBook("B101")!=null,"data persistence");
        System.out.println("ALL TESTS PASSED");
        Files.deleteIfExists(Paths.get("library-data.ser"));
    }
    private static void check(boolean ok,String name) {
        if(!ok) throw new AssertionError("FAILED: "+name);
        System.out.println("PASS: "+name);
    }
}
