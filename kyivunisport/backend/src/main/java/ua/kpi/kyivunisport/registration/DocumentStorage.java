package ua.kpi.kyivunisport.registration;

import org.springframework.web.multipart.MultipartFile;

/** Абстракція сховища файлів (DIP): зараз локальний диск, пізніше можна замінити на S3 без змін у сервісах. */
public interface DocumentStorage {
    /** @return відносний шлях збереженого файлу */
    String store(MultipartFile file, String category);
}
