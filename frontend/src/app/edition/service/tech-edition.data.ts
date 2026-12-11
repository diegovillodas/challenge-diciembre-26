import { IEdition } from '../model/edition.model';

export const TECH_EDITION: IEdition = {
  key: 'tech',
  copy: {
    part: `Parte A`,
    kicker: `Edici\u00f3n Tecnolog\u00eda \u00b7 Semana del 4 al 10 de diciembre de 2026`,
    title: `Seis looks`,
    emphasis: `de la semana`,
    lede: `Las novedades de IA m\u00e1s relevantes de la semana para el equipo de tecnolog\u00eda de una firma de moda: contenido, agentes, est\u00e1ndares, seguridad, modelos abiertos y canal.`,
    whyLabel: `Impacto para nosotros`,
    backstageTitle: `C\u00f3mo se ha hecho`,
    notes: [
      `Criterio: impacto en producto digital, datos, seguridad y canal para un retailer de moda.`,
      `Fuente primaria (blog o comunicado oficial) siempre que existe; prensa especializada cuando no.`,
      `Cada ficha enlaza a su fuente. Abre el detalle para ver la ficha completa; Esc cierra y las flechas navegan.`,
    ],
  },
  excluded: [],
  items: [
    {
      id: 'nano-banana-3', number: '01', date: `8 dic`, house: `Google DeepMind`, tag: `Imagen generativa`, tone: 'sand',
      title: `Nano Banana 3: capas editables, fondos transparentes y color de marca por HEX`,
      summary: `El modelo de imagen m\u00e1s preciso de Google a\u00edsla objetos con un toque o un prompt, separa la imagen en capas rellenando lo que quedaba oculto y genera PNG con transparencia real. Recolorea por c\u00f3digo HEX, cambia tipograf\u00edas por nombre y, v\u00eda API o Flow, exporta SVG con texto editable.`,
      blocks: [{ kind: 'facts', title: `Ficha t\u00e9cnica`, items: [
        { label: `Modelo`, value: `gemini-nano-banana-3 (solo tier de pago)` },
        { label: `Resoluci\u00f3n`, value: `1K/2K nativo; 4K y 8K por reescalado` },
        { label: `Capas`, value: `De 3 a 6 por petici\u00f3n; cada capa se factura como una imagen` },
        { label: `Precio`, value: `0,034 $ (1K) a 0,34 $ (8K); Batch API al 50 %` },
        { label: `Procedencia`, value: `SynthID y C2PA en todas las im\u00e1genes` },
      ] }],
      url: 'https://blog.google/innovation-and-ai/models-and-research/gemini-models/nano-banana-3/', source: `Google Blog`,
    },
    {
      id: 'gemini-agent-minis', number: '02', date: `9 dic`, house: `Google`, tag: `Agentes`, tone: 'sage',
      title: `Agente Gemini global y minis: agentes con identidad propia en Workspace`,
      summary: `Google despliega de forma escalonada el agente Gemini en Gmail, Docs, Sheets y Chat, con conectores v\u00eda MCP. Los team minis tienen cuenta, email y Drive propios, empiezan sin acceso a datos privados y se gobiernan desde una consola de administraci\u00f3n \u00fanica.`,
      blocks: [{ kind: 'facts', title: `Ficha t\u00e9cnica`, items: [
        { label: `Modelo base`, value: `Gemini 4 Neon` },
        { label: `Conectores`, value: `Jira, Microsoft 365, Salesforce, ServiceNow y Slack (MCP)` },
        { label: `Otros modelos`, value: `Claude Opus y Sonnet 5.5; OpenAI en preview la pr\u00f3xima semana` },
        { label: `Gobierno`, value: `Minis con identidad propia y sin accesos por defecto` },
      ] }],
      url: 'https://cloud.google.com/blog/products/ai-machine-learning/whats-new-gemini-agent', source: `Google Cloud Blog`,
    },
    {
      id: 'interoperable-context', number: '03', date: `7 dic`, house: `OpenAI \u00b7 Microsoft \u00b7 Nvidia \u00b7 Notion`, tag: `Est\u00e1ndares`, tone: 'lilac',
      title: `Interoperable Context: contexto portable entre agentes de distintos proveedores`,
      summary: `Carta abierta en la que sus firmantes se comprometen a adoptar y ampliar MCP, AGENTS.md, Agent Skills y Agent Plugins para mover instrucciones, skills y documentos entre agentes. No hay especificaci\u00f3n ni calendario y deja fuera historiales y memorias. Refuerza construir nuestra capa de agentes sobre est\u00e1ndares abiertos.`,
      blocks: [{ kind: 'tags', title: `Qui\u00e9n firma`, groups: [
        { label: `Firman`, state: 'positive', tags: [`OpenAI`, `Microsoft`, `Nvidia`, `Notion`] },
        { label: `No firman`, state: 'negative', tags: [`Anthropic`, `Google`] },
      ] }],
      url: 'https://interoperable-context.org', source: `Carta abierta Interoperable Context`,
    },
    {
      id: 'pqc-openai-anthropic', number: '04', date: `5 dic`, house: `OpenAI \u00b7 Anthropic`, tag: `Seguridad`, tone: 'oxblood',
      title: `OpenAI y Anthropic hallan debilidades criptogr\u00e1ficas y adelantan su migraci\u00f3n post-cu\u00e1ntica`,
      summary: `Probando modelos a\u00fan no publicados, ambas encontraron por separado debilidades en parte de la criptograf\u00eda de internet; no dicen qu\u00e9 algoritmos. Seg\u00fan ellas no afectan a los est\u00e1ndares post-cu\u00e1nticos del NIST ni son una amenaza inmediata, pero adelantan al primer semestre de 2027 la migraci\u00f3n de sus propios sistemas.`,
      blocks: [{ kind: 'list', title: `Qu\u00e9 hacer ahora`, ordered: true, items: [
        `Inventariar d\u00f3nde usamos RSA y ECC: TLS, firmas, tokens y VPN.`,
        `Preguntar a pasarelas de pago, CDN y proveedores cloud por su calendario post-cu\u00e1ntico.`,
        `Priorizar los algoritmos de los est\u00e1ndares PQC del NIST, que no se ven afectados.`,
        `Seguir el calendario de retirada de algoritmos que el NIST ha anunciado que adelantar\u00e1.`,
      ] }],
      url: 'https://openai.com/index/joint-statement-recent-advances-cryptography/', source: `OpenAI`,
    },
    {
      id: 'qwen4-35b-a3b', number: '05', date: `4 dic`, house: `Alibaba Qwen`, tag: `Open source`, tone: 'ecru',
      title: `Qwen4-35B-A3B: pesos abiertos Apache 2.0, contexto de 1M y una sola GPU`,
      summary: `Primer Qwen4 de pesos abiertos: un MoE con entrada de texto, imagen y v\u00eddeo y ventana nativa de 1M tokens que, cuantizado, corre en una sola GPU. Candidato para casos self-hosted en los que los datos no pueden salir de nuestra infraestructura.`,
      blocks: [{ kind: 'facts', title: `Ficha t\u00e9cnica`, items: [
        { label: `Par\u00e1metros`, value: `35B totales, 3B activos por token` },
        { label: `Contexto`, value: `1M tokens nativo` },
        { label: `Licencia`, value: `Apache 2.0` },
        { label: `Hardware`, value: `Una GPU cuantizado; en FP8 cabe en una H100` },
        { label: `Runtimes`, value: `Transformers, vLLM, SGLang, llama.cpp, MLX y Ollama` },
      ] }],
      url: 'https://www.marktechpost.com/2026/12/04/alibaba-qwen4-35b-a3b-open-weight-moe-1m-context/', source: `MarkTechPost`,
    },
    {
      id: 'android-xr-eyewear', number: '06', date: `10 dic`, house: `Samsung \u00b7 Google \u00b7 Gentle Monster`, tag: `Wearables`, tone: 'graphite',
      title: `Las gafas Android XR de Gentle Monster y Warby Parker salen a la venta`,
      summary: `Las Intelligent Eyewear de Samsung y Google no tienen pantalla: c\u00e1mara de 12 MP, altavoces abiertos, traducci\u00f3n en tiempo real, Gemini manos libres y hasta 9 h de bater\u00eda. Las venden y dan soporte las marcas de gafas, no Samsung. Nueva superficie para experiencias conversacionales de producto y tienda.`,
      blocks: [{ kind: 'facts', title: `Precios y disponibilidad`, items: [
        { label: `Warby Parker \u00b7 EE. UU.`, value: `Desde 395 $` },
        { label: `Gentle Monster \u00b7 EE. UU.`, value: `De 449 a 489 $` },
        { label: `Gentle Monster \u00b7 Corea del Sur`, value: `De 650.000 a 700.000 \u20a9` },
      ], note: `A la venta desde el 10 de diciembre; precios sin graduaci\u00f3n. Por ahora no se venden en Europa.` }],
      url: 'https://www.androidauthority.com/samsung-android-xr-smart-glasses-us-sale-3744945/', source: `Android Authority`,
    },
  ],
};
