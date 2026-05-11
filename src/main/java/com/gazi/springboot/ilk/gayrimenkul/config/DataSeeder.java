package com.gazi.springboot.ilk.gayrimenkul.config;

import com.gazi.springboot.ilk.gayrimenkul.entity.Ilan;
import com.gazi.springboot.ilk.gayrimenkul.entity.Kullanici;
import com.gazi.springboot.ilk.gayrimenkul.entity.Yorum;
import com.gazi.springboot.ilk.gayrimenkul.repository.IlanRepository;
import com.gazi.springboot.ilk.gayrimenkul.repository.YorumRepository;
import com.gazi.springboot.ilk.gayrimenkul.service.KullaniciService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

import java.util.ArrayList;
import java.util.List;

@RestController
public class DataSeeder {

    private final KullaniciService kullaniciService;
    private final IlanRepository ilanRepository;
    private final YorumRepository yorumRepository;

    public DataSeeder(KullaniciService kullaniciService, IlanRepository ilanRepository, YorumRepository yorumRepository) {
        this.kullaniciService = kullaniciService;
        this.ilanRepository = ilanRepository;
        this.yorumRepository = yorumRepository;
    }

    @GetMapping(value = "/seed", produces = "text/html")
    public String seedForm() {
        return "<html><body>" +
               "<h2>Test Verisi Oluştur</h2>" +
               "<form method='post' action='/seed' enctype='multipart/form-data'>" +
               "<label>İlanlara eklenecek resimleri seçin (birden fazla seçebilirsiniz):</label><br><br>" +
               "<input type='file' name='resimler' accept='image/*' multiple><br><br>" +
               "<button type='submit'>Test Verilerini Oluştur</button>" +
               "</form></body></html>";
    }

    @PostMapping("/seed")
    @Transactional
    public String seedData(@RequestParam(value = "resimler", required = false) List<MultipartFile> resimler) throws IOException {
        /*  Run only once if the database is empty (no ilans)
        if (ilanRepository.count() > 0) {
            return "Veriler zaten veritabanında mevcut. İşlem iptal edildi.";
        }*/

        List<Kullanici> users = new ArrayList<>();
        // 1. Create 5 Users with password 123456
        for (int i = 1; i <= 5; i++) {
            // Check if user already exists to avoid Unique Constraint Violation
            if (!kullaniciService.kullaniciVarMi("user" + i)) {
                Kullanici user = new Kullanici();
                user.setKullaniciAdi("user" + i);
                user.setSifreHash("123456");
                kullaniciService.kaydet(user);
                users.add(user);
            }
        }

        // 2. Create 2 Ilan entries for each user
        List<Ilan> ilanlar = new ArrayList<>();
        int ilanIndex = 0;
        for (Kullanici user : users) {
            for (int i = 1; i <= 2; i++) {
                Ilan ilan = new Ilan();
                ilan.setBaslik(user.getKullaniciAdi() + " Harika Fırsat " + i);
                ilan.setAciklama("Bu ilan " + user.getKullaniciAdi() + " tarafından örnek olması için oluşturuldu. Yatırımlık gayrimenkul.");
                ilan.setFiyat(1500000.0 * i + (user.getId() * 10000));
                ilan.setKonum("İstanbul/Kadıköy");
                ilan.setKullanici(user);
                
                if (resimler != null && !resimler.isEmpty()) {
                    MultipartFile currentResim = resimler.get(ilanIndex % resimler.size());
                    if (currentResim != null && !currentResim.isEmpty()) {
                        ilan.setResim(currentResim.getBytes());
                    }
                }

                ilanlar.add(ilanRepository.save(ilan));
                ilanIndex++;
            }
        }

        // 3. Add 3 comments to each Ilan from different users
        String[] randomComments = {
            "Gerçekten harika bir konumda bulunuyor! İlgileniyorum, teşekkürler.",
            "Fiyatı çok uygun geldi, en kısa zamanda iletişime geçeceğim.",
            "Detaylı bilgi alabilir miyim? Evin cephesi nedir?",
            "Yatırım için oldukça mantıklı görünüyor.",
            "Yakın zamanda görmeye gelebilir miyim?",
            "İlan açıklamanız çok net, teşekkürler.",
            "Pazarlık payı var mıdır acaba?",
            "Ulaşım açısından konumu gerçekten çok avantajlı.",
            "Bina yaşı hakkında bilgi verebilir misiniz?"
        };
        java.util.Random random = new java.util.Random();

        for (Ilan ilan : ilanlar) {
            int commentCount = 0;
            for (Kullanici user : users) {
                // Ensure comment is from a different user than the creator
                if (!user.getId().equals(ilan.getKullanici().getId())) { 
                    Yorum yorum = new Yorum();
                    yorum.setIcerik(randomComments[random.nextInt(randomComments.length)]);
                    yorum.setIlan(ilan);
                    yorum.setKullanici(user);
                    yorumRepository.save(yorum);
                    commentCount++;
                    
                    if (commentCount == 3) {
                        break; // Stop after 3 comments
                    }
                }
            }
        }
        
        return "Test verileri başarıyla oluşturuldu! (5 Kullanıcı, 10 İlan, 30 Yorum)";
    }
}
