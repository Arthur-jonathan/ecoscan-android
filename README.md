# EcoScan — Scanner Nutricional & Sustentabilidade (Android)

Aplicativo mobile Android desenvolvido em **Java (Android Studio)** alinhado aos **ODS da ONU**, combinando leitura de código de barras, integração com a **OpenFoodFacts API** e banco de dados local **SQLite** para diagnóstico nutricional e de impacto ambiental de produtos.

> **Portfólio 3D Interativo:** [arthur-jonathan.github.io](https://arthur-jonathan.github.io/)

## Funcionalidades
- Consulta de produtos por código de barras na **OpenFoodFacts API** (`OpenFoodFactsAPI`).
- Avaliação automática por categoria de saúde e impacto ambiental (`AvaliadorCategoria`).
- Cadastro e histórico local persistido em **SQLite** (`DatabaseHelper` + `ProdutoAdapter`).
- Telas dedicadas de diagnóstico, cadastro e listagem.

## Tecnologias
- Android Studio (Java)
- SQLite
- OpenFoodFacts REST API
- RecyclerView / Material UI
