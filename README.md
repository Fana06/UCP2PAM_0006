# TernakKU Android Frontend

Aplikasi Android untuk pengelolaan katalog hewan ternak. Project ini berisi frontend Kotlin dan integrasi ke REST API backend TernakKU yang disediakan pada tugas.

## Fitur

- Registrasi akun dan login melalui REST API.
- Penyimpanan JWT pada Preferences DataStore.
- Header `Authorization: Bearer <token>` otomatis untuk endpoint katalog.
- Dashboard ringkasan jumlah ternak, tersedia, dan terjual.
- Katalog dengan pencarian dan filter status.
- Detail, tambah, edit, dan hapus data ternak.
- State loading, empty, error, dan retry.
- MVVM, Repository Pattern, Retrofit, OkHttp, Coroutines, dan Navigation Compose.

## Membuka project

1. Ekstrak folder `UCP2_Frontend`.
2. Android Studio: pilih **Open** lalu pilih folder `UCP2_Frontend`.
3. Tunggu Gradle Sync selesai.
4. Pastikan Android SDK API 37 tersedia dan Gradle JDK menggunakan JDK 17 atau lebih baru.
5. Jalankan backend terlebih dahulu.
6. Jalankan aplikasi pada Android Emulator.

## Backend

Project ini mengonsumsi backend `ternak-be` yang disediakan pada instruksi UCP 2. Backend dijalankan secara terpisah. Untuk emulator Android, `10.0.2.2` mengarah ke `localhost` pada komputer.

Base URL ada di:

`app/src/main/java/com/fana06/ternakku/data/remote/ApiConfig.kt`

Nilai default:

`http://10.0.2.2:3000/api/v1/`

Untuk HP fisik, ganti `10.0.2.2` dengan IPv4 laptop dan pastikan keduanya berada pada jaringan yang sama.

## Kontrak API yang digunakan

- `POST /auth/register`
- `POST /auth/login`
- `GET /hewan`
- `GET /hewan/{id}`
- `POST /hewan`
- `PUT /hewan/{id}`
- `DELETE /hewan/{id}`

Endpoint katalog memerlukan JWT Bearer. Registrasi membutuhkan `username`, `email`, dan `password`. Login membutuhkan `email` dan `password`.

Data katalog menggunakan `nama`, `jenis`, `tanggal_lahir`, `harga`, dan `status`. Status yang digunakan backend adalah `tersedia` atau `terjual`.

## Dokumentasi Pengujian Postman
<img width="1920" height="1080" alt="image" src="https://github.com/user-attachments/assets/cb48a3ae-2492-4ab9-ac1c-ef01a89fb9f4" />
<img width="1920" height="1080" alt="image" src="https://github.com/user-attachments/assets/d2f7f0ba-3686-432e-b712-7daaf365ee21" />
<img width="1920" height="1080" alt="image" src="https://github.com/user-attachments/assets/4ab3a506-ff0f-4652-9f9b-920d48ec59cd" />
<img width="1920" height="1080" alt="image" src="https://github.com/user-attachments/assets/3b53d841-b582-4b3a-98c4-6f2f3b606d31" />
<img width="1920" height="1080" alt="image" src="https://github.com/user-attachments/assets/f52c69e9-373f-4db2-9d1d-d504db9be791" />
<img width="1920" height="1080" alt="image" src="https://github.com/user-attachments/assets/a0fbca40-3fe5-4c4b-88cf-dc289853c021" />
<img width="1920" height="1080" alt="image" src="https://github.com/user-attachments/assets/246c2fc8-eac6-43c6-a1d3-785158b2d2f2" />


## Catatan

- Akun tidak ditanamkan di aplikasi. Gunakan layar **Daftar** untuk membuat akun melalui backend.
- `usesCleartextTraffic` aktif karena backend tugas dijalankan melalui HTTP lokal. Untuk deployment, gunakan HTTPS dan konfigurasi jaringan produksi yang sesuai.
- Source Kotlin berada di `app/src/main/java/com/fana06/ternakku` dan resource Android berada di `app/src/main/res`.
