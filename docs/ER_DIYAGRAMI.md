# LibraGuard — Veritabanı ER Diyagramı

LibraGuard veritabanı geliştirme/test ortamında **H2**, canlı ortamda (`prod` profili / `docker-compose.yml`) **PostgreSQL 16** üzerinde çalışan **7 ilişkisel tablodan** oluşur.

```mermaid
erDiagram
    USERS {
        bigint id PK
        varchar username UK
        varchar full_name
        varchar email UK
        varchar password_hash
        varchar role "ADMIN | LIBRARIAN | MEMBER"
        timestamp created_at
    }

    BOOKS {
        bigint id PK
        varchar title
        varchar author
        varchar isbn UK "10 veya 13 hane"
        varchar category
        int total_copies
        int available_copies
        varchar description
        varchar quote
        int favorite_count "En cok favorilenenler"
    }

    MEMBERS {
        bigint id PK
        varchar full_name
        varchar email UK
        boolean active
        timestamp created_at
    }

    LOANS {
        bigint id PK
        bigint book_id FK
        bigint member_id FK
        date borrow_date
        date due_date "+14 gun"
        date return_date
        varchar status "ACTIVE | RETURNED"
        int fine_amount "5 TL/gun, max 150 TL"
    }

    RESERVATIONS {
        bigint id PK
        bigint book_id FK
        bigint member_id FK
        varchar status "WAITING | COMPLETED | CANCELLED"
        date target_date "Hedef rezervasyon tarihi"
        timestamp created_at
    }

    FEEDBACKS {
        bigint id PK
        varchar type "COMPLAINT | SUGGESTION"
        varchar status "OPEN | IN_PROGRESS | RESOLVED"
        varchar category
        varchar subject
        varchar message
        varchar user_name
        varchar user_email
        varchar admin_reply
        timestamp created_at
        timestamp updated_at
    }

    AUDIT_LOGS {
        bigint id PK
        varchar actor
        varchar action
        varchar target
        varchar details
        timestamp created_at
    }

    BOOKS ||--o{ LOANS : "odunc_verilir"
    MEMBERS ||--o{ LOANS : "odunc_alir"
    BOOKS ||--o{ RESERVATIONS : "rezerve_edilir"
    MEMBERS ||--o{ RESERVATIONS : "siraya_girer"
```

## Tablo Özeti
- **`users`**: BCrypt ile şifrelenmiş kullanıcı hesapları ve 3 rol (`ADMIN`, `LIBRARIAN`, `MEMBER`).
- **`books`**: 10/13 haneli benzersiz ISBN ve benzersiz kitap adı, stok bilgisi, açıklama, alıntı ve favori sayısı (`favorite_count`).
- **`members`**: Benzersiz ad soyad ve e-posta ile kütüphane üyeleri ve aktif/pasif durumu.
- **`loans`**: Ödünç/iade kayıtları, son teslim tarihi ve gecikme cezası.
- **`reservations`**: Stoktan bağımsız olarak belirtilen hedef tarihe (`target_date`) göre oluşturulan rezervasyon kayıtları.
- **`feedbacks`**: Üyelerden gelen şikayet, öneri ve pasif üyelik aktifleştirme talepleri + yönetici yanıtları.
- **`audit_logs`**: Rol ve kişi bazlı filtrelenebilir sistem işlem geçmişi kayıtları (stok artırım, rol değişikliği, üye aktifleştirme, geri bildirim, ödünç/iade, rezervasyon).
