package br.fatecgru.ecoscan.utils;

/**
 * Motor de Regras de Negócio do EcoScan.
 * Responsável por analisar ingredientes e embalagens para calcular notas automaticamente,
 * e fornecer as diretrizes de cada categoria (Saudável vs. Não Saudável).
 */
public class AvaliadorCategoria {

    public static String obterPadraoSaudavel(String categoria) {
        switch (categoria) {
            case "Bebidas (Sucos)":
                return "Um suco saudável é 100% fruta integral prensada, sem adição de água, açúcares ou conservantes. A embalagem ideal é de vidro reciclável ou retornável.";
            case "Alimentos":
                return "Alimentos saudáveis são in natura ou minimamente processados (ex: grãos integrais, sementes, orgânicos). Evitam conservantes e vêm em embalagens biodegradáveis ou a granel.";
            case "Cosméticos":
                return "Cosméticos limpos usam ingredientes naturais, biodegradáveis e cruelty-free. Priorizam formatos sólidos (menos água) e embalagens sem plástico (papel kraft, alumínio).";
            case "Limpeza":
                return "Produtos de limpeza sustentáveis usam tensoativos biodegradáveis e base vegetal, dispensando derivados de petróleo. Embalagens são de plástico 100% reciclado ou refil.";
            default:
                return "Prioriza ingredientes naturais/orgânicos, ausência de químicos nocivos e embalagem sustentável (vidro, papel, biodegradável).";
        }
    }

    public static String obterPadraoNaoSaudavel(String categoria) {
        switch (categoria) {
            case "Bebidas (Sucos)":
                return "Vendido como 'néctar' ou 'refresco', possui menos de 30% de fruta real, diluído em água com xarope de açúcar, corantes e aromatizantes. Embalagem multicamadas (difícil reciclagem).";
            case "Alimentos":
                return "Ultraprocessados, ricos em gorduras (ex: óleo de palma), excesso de sódio, açúcares ocultos (xaropes) e aditivos químicos. Frequentemente vendidos em plásticos de uso único.";
            case "Cosméticos":
                return "Fórmulas cheias de água, parabenos, triclosan, sulfatos agressivos e microplásticos. Vendidos em frascos plásticos de uso único (polietileno) não retornáveis.";
            case "Limpeza":
                return "Derivados petroquímicos, fragrâncias artificiais e compostos tóxicos para a vida aquática. Vendidos em plásticos virgens pesados.";
            default:
                return "Rico em aditivos artificiais, produtos petroquímicos, excesso de conservantes/sódio/açúcar e embalado em plásticos não recicláveis.";
        }
    }

    public static int calcularPontuacaoSaude(String ingredientes) {
        int score = 100;
        if (ingredientes == null || ingredientes.isEmpty()) return score;

        String ing = ingredientes.toLowerCase();

        // Penalizações (Vilões da Saúde - ODS 3)
        if (ing.contains("xarope")) score -= 25;
        if (ing.contains("açúcar") || ing.contains("acucar")) score -= 20;
        if (ing.contains("néctar") || ing.contains("nectar")) score -= 20;
        if (ing.contains("corante")) score -= 15;
        if (ing.contains("aromatizante") || ing.contains("aroma artificial")) score -= 15;
        if (ing.contains("sódio") || ing.contains("sodio")) score -= 15;
        if (ing.contains("parabeno")) score -= 25;
        if (ing.contains("triclosan")) score -= 30;
        if (ing.contains("sulfato")) score -= 10;
        if (ing.contains("óleo de palma") || ing.contains("oleo de palma") || ing.contains("gordura vegetal")) score -= 15;

        // Bonificações
        if (ing.contains("integral")) score += 15;
        if (ing.contains("orgânico") || ing.contains("organico")) score += 20;
        if (ing.contains("natural")) score += 10;

        return Math.max(0, Math.min(100, score));
    }

    public static int calcularPontuacaoAmbiental(String ingredientes, String embalagem) {
        int score = 100;
        if (ingredientes == null) ingredientes = "";
        if (embalagem == null) embalagem = "";

        String ing = ingredientes.toLowerCase();
        String emb = embalagem.toLowerCase();

        // Penalizações (Vilões do Meio Ambiente - ODS 12)
        if (emb.contains("polietileno") || emb.contains("plástico") || emb.contains("plastico")) score -= 25;
        if (emb.contains("multicamadas") || emb.contains("tetra pak") || emb.contains("caixinha")) score -= 15;
        if (ing.contains("microplástico") || ing.contains("microplastico")) score -= 35;
        if (ing.contains("óleo de palma") || ing.contains("oleo de palma")) score -= 25;
        if (ing.contains("petroquímico") || ing.contains("petroquimico")) score -= 30;
        if (emb.contains("uso único") || emb.contains("descartável") || emb.contains("descartavel")) score -= 20;

        // Bonificações
        if (emb.contains("vidro")) score += 20;
        if (emb.contains("biodegradável") || emb.contains("biodegradavel")) score += 25;
        if (emb.contains("papel") || emb.contains("kraft") || emb.contains("papelão")) score += 15;
        if (emb.contains("refil") || emb.contains("retornável") || emb.contains("retornavel")) score += 20;
        if (ing.contains("sólido") || ing.contains("solido") || emb.contains("zero plástico")) score += 20;
        if (ing.contains("orgânico") || ing.contains("organico")) score += 15;

        return Math.max(0, Math.min(100, score));
    }

    public static String calcularNotaLetra(int pontuacao) {
        if (pontuacao >= 85) return "A";
        if (pontuacao >= 70) return "B";
        if (pontuacao >= 50) return "C";
        if (pontuacao >= 30) return "D";
        return "E";
    }

    /**
     * Retorna um Array de String com 2 posições:
     * [0] = Nível de Greenwashing (Nenhum, Baixo, Médio, Alto)
     * [1] = Explicação detalhada
     */
    public static String[] detectarGreenwashing(String nomeProduto, String ingredientes, String embalagem) {
        String texto = (nomeProduto + " " + embalagem).toLowerCase();
        String ing = ingredientes.toLowerCase();

        boolean temApeloVerde = texto.contains("fit") || texto.contains("natural") || texto.contains("bio") || 
                               texto.contains("eco") || texto.contains("floresta") || texto.contains("verde") || 
                               texto.contains("sustentável");

        boolean temProblemaCritico = ing.contains("xarope") || ing.contains("açúcar") || ing.contains("néctar") || 
                                     ing.contains("corante artificial") || texto.contains("polietileno") || 
                                     texto.contains("plástico") || ing.contains("óleo de palma") || 
                                     ing.contains("parabeno") || ing.contains("microplástico");

        if (temApeloVerde && temProblemaCritico) {
            return new String[]{
                "Alto", 
                "Atenção! O rótulo usa termos sedutores como 'Fit', 'Natural' ou 'Eco', mas a composição revela ingredientes ultraprocessados ou plásticos poluentes. Isso mascara o real impacto do produto."
            };
        } else if (temApeloVerde && !temProblemaCritico) {
            return new String[]{
                "Baixo", 
                "O produto faz alegações ecológicas no rótulo, mas a análise de ingredientes e embalagem confirma que são alegações verdadeiras."
            };
        } else if (!temApeloVerde && temProblemaCritico) {
            return new String[]{
                "Nenhum", 
                "O produto tem baixo desempenho ambiental e de saúde, mas é honesto (não utiliza falsos apelos ecológicos no rótulo)."
            };
        } else {
            return new String[]{
                "Nenhum", 
                "Sem sinais de greenwashing. Produto íntegro."
            };
        }
    }

    /**
     * Gera uma sugestão de troca inteligente baseada na categoria e na nota que o produto tirou.
     */
    public static String sugerirAlternativa(String categoria, int pontuacaoGeral) {
        boolean produtoRuim = pontuacaoGeral < 60; // Notas C, D ou E

        switch (categoria) {
            case "Bebidas (Sucos)":
                if (produtoRuim) {
                    return "Troque por suco 100% integral (sem adição de água ou açúcar) em garrafa de vidro, ou água saborizada natural.";
                } else {
                    return "Ótima escolha! Continue optando por sucos in-natura ou integrais em embalagens recicláveis (vidro).";
                }
            case "Alimentos":
                if (produtoRuim) {
                    return "Substitua este ultraprocessado por opções in-natura, grãos integrais, frutas ou lanches feitos em casa. Prefira compras a granel para evitar plástico.";
                } else {
                    return "Boa escolha! Mantenha a preferência por alimentos orgânicos, integrais e com poucas embalagens (ou biodegradáveis).";
                }
            case "Cosméticos":
                if (produtoRuim) {
                    return "Experimente versões sólidas em barra (shampoo/sabonete) que dispensam embalagens plásticas e não utilizam derivados de petróleo, sulfatos ou parabenos.";
                } else {
                    return "Excelente! Cosméticos naturais e cruelty-free em embalagens sustentáveis são a melhor opção para a saúde e os oceanos.";
                }
            case "Limpeza":
                if (produtoRuim) {
                    return "Opte por produtos de limpeza concentrados, em cápsulas hidrossolúveis ou à base de ingredientes naturais (vinagre, bicarbonato). Prefira embalagens de refil.";
                } else {
                    return "Perfeito! A limpeza ecológica protege a vida aquática e reduz o consumo de plástico de uso único.";
                }
            default:
                if (produtoRuim) {
                    return "Procure versões naturais, orgânicas ou artesanais deste produto, dando preferência a embalagens de vidro, papel ou a granel.";
                } else {
                    return "Ótima escolha sustentável e consciente!";
                }
        }
    }
}
