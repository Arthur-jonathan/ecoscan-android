<div align="center">
  <h1>EcoScan — Scanner Nutricional &amp; Diagnóstico ESG</h1>
  <p><strong>Aplicativo Android nativo em Java alinhado aos ODS 3 e 12 da ONU, com leitura de código de barras, integração à OpenFoodFacts API e persistência local em SQLite.</strong></p>

  <p>
    <img src="https://img.shields.io/badge/Android_Studio-3DDC84?style=flat-square&logo=android&logoColor=0f172a" alt="Android" />
    <img src="https://img.shields.io/badge/Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white" alt="Java" />
    <img src="https://img.shields.io/badge/SQLite-003B57?style=flat-square&logo=sqlite&logoColor=white" alt="SQLite" />
    <img src="https://img.shields.io/badge/OpenFoodFacts_REST_API-0f172a?style=flat-square" alt="OpenFoodFacts" />
    <img src="https://img.shields.io/badge/ODS_3_%26_ODS_12-166534?style=flat-square" alt="ODS ONU" />
  </p>

  <p>
    <a href="https://github.com/Arthur-jonathan/ecoscan-android/releases/download/v1.0.0/EcoScan-v1.0.apk">
      <img src="https://img.shields.io/badge/%E2%AC%87_Baixar_APK_Android_(v1.0)-38bdf8?style=for-the-badge&logo=android&logoColor=09131f" alt="Baixar APK EcoScan" />
    </a>
    <a href="https://arthur-jonathan.github.io/demos/ecoscan.html">
      <img src="https://img.shields.io/badge/Testar_Scanner_no_Navegador-131a29?style=for-the-badge&logo=googlechrome&logoColor=c1f17b" alt="Demo EcoScan" />
    </a>
  </p>

  <img src="https://raw.githubusercontent.com/Arthur-jonathan/Arthur-jonathan/main/assets/ecoscan.svg" alt="EcoScan Android Preview" width="100%" />
</div>

---

## Sobre o Aplicativo

O **EcoScan** auxilia consumidores a tomarem decisões conscientes sobre saúde (**ODS 3**) e consumo responsável (**ODS 12**). Ao escanear ou informar o código de barras de um produto, o aplicativo consulta a **OpenFoodFacts REST API**, calcula indicadores nutricionais e socioambientais, sinaliza possíveis práticas de *greenwashing* e armazena o histórico offline em **SQLite**.

## Estrutura do Projeto

```text
app/src/main/java/br/fatecgru/ecoscan/
├── MainActivity.java              # Busca por código de barras, histórico e navegação
├── CadastroActivity.java          # Registro manual complementar de produtos
├── DiagnosticoActivity.java       # Exibição detalhada das notas de saúde, impacto ambiental e alertas
├── adapter/
│   └── ProdutoAdapter.java        # Renderização eficiente da lista de produtos avaliados
├── database/
│   └── DatabaseHelper.java        # Gerenciamento SQLiteOpenHelper e persistência local
├── model/
│   └── Produto.java               # Modelo de domínio do item analisado
└── utils/
    ├── OpenFoodFactsAPI.java      # Cliente HTTP para consumo da API pública OpenFoodFacts
    └── AvaliadorCategoria.java    # Motor de classificação nutricional, ambiental e greenwashing
```

## Instalar Direto no Celular Android (`.APK`)

1. Baixe o aplicativo oficial assinado **[EcoScan-v1.0.apk](https://github.com/Arthur-jonathan/ecoscan-android/releases/download/v1.0.0/EcoScan-v1.0.apk)** na aba **[Releases](https://github.com/Arthur-jonathan/ecoscan-android/releases/tag/v1.0.0)**.
2. Toque no arquivo baixado no seu smartphone Android (7.0+) e confirme em **Instalar** (caso o Play Protect exiba aviso de desenvolvedor independente fora da Play Store, selecione *Mais detalhes → Instalar assim mesmo*).
3. Escaneie códigos de barras reais com a câmera do aparelho para consultar a **OpenFoodFacts API** e salvar diagnósticos no **SQLite**.

## Como Executar pelo Android Studio

1. Clone o repositório e abra no **Android Studio**:
   ```bash
   git clone https://github.com/Arthur-jonathan/ecoscan-android.git
   ```
2. Aguarde a sincronização do Gradle e execute em um dispositivo Android ou emulador com acesso à internet.

> Você também pode testar consultas reais à OpenFoodFacts API direto no navegador pela **[Demo Interativa do EcoScan](https://arthur-jonathan.github.io/demos/ecoscan.html)**.

---

<div align="center">
  <sub>Desenvolvido por <strong>Arthur Lima</strong> · <a href="https://arthur-jonathan.github.io/">Portfólio 3D</a> · <a href="https://www.linkedin.com/in/arthur-jonathan-lima/">LinkedIn</a></sub>
</div>
