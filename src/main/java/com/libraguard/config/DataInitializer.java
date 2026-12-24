package com.libraguard.config;

import com.libraguard.model.Book;
import com.libraguard.model.Member;
import com.libraguard.repository.BookRepository;
import com.libraguard.repository.MemberRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@ConditionalOnProperty(name = "libraguard.seed.enabled", havingValue = "true")
public class DataInitializer implements CommandLineRunner {

    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;

    public DataInitializer(BookRepository bookRepository, MemberRepository memberRepository) {
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
    }

    @Override
    public void run(String... args) {
        if (bookRepository.count() == 0) {
            bookRepository.saveAll(List.of(
                    new Book("Clean Code", "Robert C. Martin", "9780132350884", "Yazılım", 4, 4),
                    new Book("Suç ve Ceza", "Fyodor Dostoyevski", "9789750719387", "Roman", 3, 3),
                    new Book("Kürk Mantolu Madonna", "Sabahattin Ali", "9789753638029", "Roman", 5, 5),
                    new Book("Effective Java", "Joshua Bloch", "9780134685991", "Yazılım", 2, 2),
                    new Book("Sapiens", "Yuval Noah Harari", "9786055029357", "Tarih", 3, 3)
            ));
        }

        if (memberRepository.count() == 0) {
            memberRepository.saveAll(List.of(
                    new Member("Ayşe Yılmaz", "ayse.yilmaz@libraguard.local", true),
                    new Member("Mehmet Kaya", "mehmet.kaya@libraguard.local", true),
                    new Member("Zeynep Demir", "zeynep.demir@libraguard.local", true),
                    new Member("Can Öztürk", "can.ozturk@libraguard.local", false)
            ));
        }
    }
}
