package com.dash.dash_analitics.service;

import com.dash.dash_analitics.model.Features;
import com.dash.dash_analitics.model.SkinRaw;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes para FeatureExtractor
 */
@SpringBootTest
public class FeatureExtractorTest {
    
    private FeatureExtractor featureExtractor;
    
    @BeforeEach
    void setUp() {
        featureExtractor = new FeatureExtractor();
    }
    
    @Test
    public void testExtractBasicFeatures() {
        SkinRaw skin = SkinRaw.builder()
                .skinNameEn("AK-47 | Redline (Field-Tested)")
                .precoAtual(new BigDecimal("100.00"))
                .precoSteam(new BigDecimal("120.00"))
                .exterior("Field-Tested")
                .weapon("AK-47")
                .rarity("Classified")
                .itemType("Rifle")
                .vendas24h(5)
                .vendas7d(25)
                .ultimaVenda(LocalDateTime.now().minusHours(2))
                .build();
        
        Features features = featureExtractor.extract(skin);
        
        assertNotNull(features);
        assertEquals("AK-47 | Redline (Field-Tested)", features.getSkinNameEn());
        assertEquals(new BigDecimal("100.00"), features.getPrecoAtual());
        assertEquals(new BigDecimal("120.00"), features.getPrecoSteam());
        assertEquals("Field-Tested", features.getExterior());
        assertEquals("AK-47", features.getWeapon());
        assertEquals("Classified", features.getRarity());
        assertEquals("Rifle", features.getItemType());
        assertEquals(5, features.getVendas24h());
        assertEquals(25, features.getVendas7d());
    }
    
    @Test
    public void testExtractWithCompetitorPrices() {
        SkinRaw skin = SkinRaw.builder()
                .skinNameEn("Test Skin")
                .precoAtual(new BigDecimal("100.00"))
                .precosConcorrentes(Arrays.asList(
                        new BigDecimal("95.00"),
                        new BigDecimal("105.00"),
                        new BigDecimal("100.00"),
                        new BigDecimal("110.00"),
                        new BigDecimal("90.00")
                ))
                .build();
        
        Features features = featureExtractor.extract(skin);
        
        assertNotNull(features);
        assertNotNull(features.getMedianaConcorrentes());
        assertNotNull(features.getMediaConcorrentes());
        assertNotNull(features.getMinConcorrentes());
        assertNotNull(features.getMaxConcorrentes());
        
        // Mediana de [90, 95, 100, 105, 110] = 100
        assertEquals(new BigDecimal("100.00"), features.getMedianaConcorrentes());
        
        // Média = (90 + 95 + 100 + 105 + 110) / 5 = 100
        assertEquals(new BigDecimal("100.00"), features.getMediaConcorrentes());
        
        // Min = 90, Max = 110
        assertEquals(new BigDecimal("90.00"), features.getMinConcorrentes());
        assertEquals(new BigDecimal("110.00"), features.getMaxConcorrentes());
    }
    
    @Test
    public void testExtractWithHistoricalPrices() {
        SkinRaw skin = SkinRaw.builder()
                .skinNameEn("Test Skin")
                .precoAtual(new BigDecimal("100.00"))
                .historicoPrecos(Arrays.asList(
                        new BigDecimal("95.00"),
                        new BigDecimal("98.00"),
                        new BigDecimal("102.00"),
                        new BigDecimal("105.00"),
                        new BigDecimal("100.00")
                ))
                .build();
        
        Features features = featureExtractor.extract(skin);
        
        assertNotNull(features);
        assertNotNull(features.getMedianaHistorico());
        assertNotNull(features.getMediaHistorico());
        assertNotNull(features.getMinHistorico());
        assertNotNull(features.getMaxHistorico());
        assertNotNull(features.getStdHistorico());
        assertNotNull(features.getVolatilidadeHistorico());
    }
    
    @Test
    public void testExtractWithNullData() {
        SkinRaw skin = SkinRaw.builder()
                .skinNameEn("Test Skin")
                .precoAtual(new BigDecimal("100.00"))
                .precosConcorrentes(null)
                .historicoPrecos(null)
                .vendas24h(null)
                .vendas7d(null)
                .ultimaVenda(null)
                .build();
        
        Features features = featureExtractor.extract(skin);
        
        assertNotNull(features);
        assertEquals(BigDecimal.ZERO, features.getMedianaConcorrentes());
        assertEquals(BigDecimal.ZERO, features.getMediaConcorrentes());
        assertEquals(0, features.getVendas24h());
        assertEquals(0, features.getVendas7d());
        assertEquals(Integer.MAX_VALUE, features.getTempoUltimaVendaSec());
    }
}


