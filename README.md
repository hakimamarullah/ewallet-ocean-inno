# Pertanyaan Tambahan

### 1. Bagaimana Anda memastikan bahwa operasi kredit dan debit bersifat atomic?
- Dengan membungkus logika kredit/debit dalam **transaksi database** (`@Transactional`).
- Operasi update saldo dan pencatatan transaksi dilakukan dalam satu unit kerja sehingga **all-or-nothing**.
- Menggunakan **locking** (optimistic/pessimistic) untuk mencegah update bersamaan pada record yang sama.
- **A (Atomicity)** dari ACID dijaga karena setiap transaksi hanya bisa sukses penuh atau gagal sepenuhnya.

---

### 2. Jelaskan potensi race condition yang mungkin terjadi dalam sistem ini dan bagaimana Anda mengatasinya.
- **Race condition** terjadi jika dua thread mencoba mengupdate saldo user yang sama secara paralel.
- Dampak: hasil akhir saldo tidak konsisten (lost update).
- Solusi:
    - **Optimistic Locking**: gunakan `@Version` agar konflik update terdeteksi dan transaksi bisa di-retry.
    - **Pessimistic Locking**: gunakan `@Lock(LockModeType.PESSIMISTIC_WRITE)` atau `SELECT ... FOR UPDATE` untuk mengunci row sampai transaksi selesai.
- **I (Isolation)** dari ACID dipastikan dengan level isolasi transaksi yang tepat (misalnya `REPEATABLE READ` atau `SERIALIZABLE`).

---

### 3. Bagaimana Anda akan mengimplementasikan rollback mekanisme jika terjadi kegagalan di tengah proses transaksi?
- Gunakan **Spring @Transactional** → otomatis rollback jika terjadi exception runtime.
- Jika transaksi gagal (misalnya error saat update atau insert), perubahan yang sudah dilakukan tidak akan di-commit.
- Bisa juga menambahkan **custom exception handling** untuk memastikan rollback sesuai kebutuhan bisnis.
- **C (Consistency)** tetap terjaga karena rollback mengembalikan data ke kondisi valid terakhir.

---

### (extras) Bagaimana menjaga Durability?
- Setelah commit, perubahan akan tersimpan secara permanen di database.
- Database (misalnya PostgreSQL/MySQL) menggunakan **WAL (Write Ahead Log)** untuk memastikan data tidak hilang meski terjadi crash.
- **D (Durability)** dari ACID dijamin oleh mekanisme penyimpanan database.
