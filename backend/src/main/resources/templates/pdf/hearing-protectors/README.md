# Assets dos Protetores Auditivos (Backend)

Forneça nesta pasta os cinco arquivos SVG/PNG reais indicados no formulário físico.
Atualmente existem placeholders SVG que devem ser substituídos por imagens reais dos modelos.

Arquivos esperados:
- `3m-plug.svg` — protetor auditivo 3M tipo plug
- `3m-capacete.svg` — protetor 3M tipo abafador acoplado a capacete
- `msa-abafador.svg` — protetor MSA tipo abafador
- `3m-headset.svg` — protetor 3M tipo abafador/headset
- `msa-headset.svg` — protetor MSA tipo abafador/headset

O método `protectorImage()` em `PdfDocumentService` carrega esses assets do classpath
e os embute como base64 no HTML que é convertido para PDF.

Dimensões recomendadas: 120x96px (proporção 5:4), fundo transparente.
