package service;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import model.*;

public final class DataStore {
    private DataStore() {}
    private static final Path FILE = Paths.get("library-data.ser");

    public static void save(List<Book> books, List<LibraryUser> users, List<Loan> loans) {
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(FILE))) {
            out.writeObject(new ArrayList<>(books));
            out.writeObject(new ArrayList<>(users));
            out.writeObject(new ArrayList<>(loans));
        } catch (IOException ex) {
            throw new IllegalStateException("Could not save library data: " + ex.getMessage(), ex);
        }
    }
    @SuppressWarnings("unchecked")
    public static Object[] load() {
        if (!Files.exists(FILE)) return new Object[]{new ArrayList<Book>(), new ArrayList<LibraryUser>(), new ArrayList<Loan>()};
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(FILE))) {
            return new Object[]{in.readObject(), in.readObject(), in.readObject()};
        } catch (IOException | ClassNotFoundException ex) {
            throw new IllegalStateException("Could not read library-data.ser. Move the damaged file aside and restart. Details: " + ex.getMessage(), ex);
        }
    }
}
