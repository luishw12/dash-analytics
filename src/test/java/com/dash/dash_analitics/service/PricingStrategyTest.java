package com.dash.dash_analitics.service;

import com.dash.dash_analitics.config.SkinAnalysisProperties;
import com.dash.dash_analitics.model.Features;
import com.dash.dash_analitics.model.SkinRaw;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes para PricingStrategy
 */
@SpringBootTest
public class PricingStrategyTest {
    
    private PricingStrategy pricingStrategy;
    private SkinAnalysisProperties properties;
    
    @BeforeEach
    void setUp() {
        properties = new SkinAnalysisProperties();
        pricingStrategy = new PricingStrategy(properties);
    }
    
    @Test
    public void testCalculateLiquidValue() {
        BigDecimal precoVenda = new BigDecimal("100.00");
        BigDecimal valorLiquido = pricingStrategy.calculateLiquidValue(precoVenda);
        
        // Com taxa de 5%, valor líquido deve ser 95.00
        assertEquals(new BigDecimal("95.00"), valorLiquido);
    }
    
    @Test
    public void testCalculateMargin() {
        BigDecimal precoAtual = new BigDecimal("80.00");
        BigDecimal valorLiquido = new BigDecimal("95.00");
        BigDecimal margem = pricingStrategy.calculateMargin(precoAtual, valorLiquido);
        
        assertEquals(new BigDecimal("15.00"), margem);
    }
    
    @Test
    public void testCalculateMarginPercentage() {
        BigDecimal precoAtual = new BigDecimal("80.00");
        BigDecimal valorLiquido = new BigDecimal("95.00");
        BigDecimal margemPct = pricingStrategy.calculateMarginPercentage(precoAtual, valorLiquido);
        
        // (95 - 80) / 80 * 100 = 18.75%
        assertEquals(new BigDecimal("18.75"), margemPct);
    }
    
    @Test
    public void testSuggestPrice() {
        SkinRaw skin = SkinRaw.builder()
                .precoAtual(new BigDecimal("80.00"))
                .precosConcorrentes(Arrays.asList(
                        new BigDecimal("90.00"),
                        new BigDecimal("95.00"),
                        new BigDecimal("100.00"),
                        new BigDecimal("85.00"),
                        new BigDecimal("92.00")
                ))
                .build();
        
        Features features = Features.builder()
                .liquidezNorm(new BigDecimal("0.5"))
                .build();
        
        BigDecimal precoSugerido = pricingStrategy.suggestPrice(skin, features);
        
        assertNotNull(precoSugerido);
        assertTrue(precoSugerido.compareTo(skin.getPrecoAtual()) > 0);
    }
    
    @Test
    public void testCalculateDiscountVsMedian() {
        BigDecimal precoAtual = new BigDecimal("80.00");
        BigDecimal medianaConcorrentes = new BigDecimal("100.00");
        BigDecimal desconto = pricingStrategy.calculateDiscountVsMedian(precoAtual, medianaConcorrentes);
        
        // (100 - 80) / 100 * 100 = 20%
        assertEquals(new BigDecimal("20.00"), desconto);
    }
}


