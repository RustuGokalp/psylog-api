package com.gokalp.psylog_api.config;

import com.gokalp.psylog_api.entity.PageHero;
import com.gokalp.psylog_api.entity.PageKey;
import com.gokalp.psylog_api.repository.PageHeroRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

// Verifies the page hero seed: it inserts the five fixed records at startup
// and never overwrites what the admin has already edited.
@SpringBootTest
class PageHeroSeedTest {

    @Autowired
    private DataInitializer dataInitializer;

    @Autowired
    private PageHeroRepository pageHeroRepository;

    @Test
    void seed_createsFiveRecordsWithExpectedDefaults() {
        assertThat(pageHeroRepository.count()).isEqualTo(5);

        PageHero home = pageHeroRepository.findByPageKey(PageKey.HOME).orElseThrow();
        assertThat(home.getSubtitle()).isEqualTo("Çocuk ve Ergen Klinik Psikoloğu");
        assertThat(home.getTitle()).isEqualTo("Tuğçe Tekin");
        assertThat(home.getJobTitle()).isEqualTo("Klinik Psikolog");
        assertThat(home.getDescription()).isEqualTo("Çocuğunuzun iç dünyasını anlamak, birlikte büyümek ve iyileşmek için buradayım. Güvenli, sıcak ve destekleyici bir ortamda yanınızdayım.");

        PageHero about = pageHeroRepository.findByPageKey(PageKey.ABOUT).orElseThrow();
        assertThat(about.getSubtitle()).isEqualTo("Hakkımda");
        assertThat(about.getTitle()).isEqualTo("Klinik Psikolog Tuğçe Tekin");
        assertThat(about.getJobTitle()).isNull();

        PageHero specializations = pageHeroRepository.findByPageKey(PageKey.SPECIALIZATIONS).orElseThrow();
        assertThat(specializations.getSubtitle()).isEqualTo("Uzmanlık Alanları");
        assertThat(specializations.getTitle()).isEqualTo("Çalışma Alanlarım");
    }

    @Test
    void seed_isIdempotent_doesNotOverwriteExistingRecords() {
        PageHero posts = pageHeroRepository.findByPageKey(PageKey.POSTS).orElseThrow();
        posts.setTitle("Admin tarafından düzenlendi");
        pageHeroRepository.save(posts);

        dataInitializer.run();

        assertThat(pageHeroRepository.count()).isEqualTo(5);
        assertThat(pageHeroRepository.findByPageKey(PageKey.POSTS).orElseThrow().getTitle())
                .isEqualTo("Admin tarafından düzenlendi");

        // restore so the shared context is left as seeded
        PageHero restored = pageHeroRepository.findByPageKey(PageKey.POSTS).orElseThrow();
        restored.setTitle("Yazılarım");
        pageHeroRepository.save(restored);
    }
}
