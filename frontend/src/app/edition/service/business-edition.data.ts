import { IEdition } from '../model/edition.model';

export const BUSINESS_EDITION: IEdition = {
  key: 'business',
  copy: {
    part: `Parte B`,
    kicker: `Edici\u00f3n Negocio \u00b7 Semana del 4 al 10 de diciembre de 2026`,
    title: `Lo que importa`,
    emphasis: `para el negocio`,
    lede: `Cuatro de las seis novedades de la semana, contadas sin jerga para equipos de marca, producto, retail y direcci\u00f3n: qu\u00e9 ha pasado y qu\u00e9 significa para nosotros.`,
    brief: [
      `Dos oportunidades para actuar ya: im\u00e1genes de campa\u00f1a con IA y asistentes que trabajan dentro del equipo.`,
      `Una tendencia de canal que conviene seguir: las gafas con IA llegan de la mano de marcas de moda.`,
      `Un riesgo que hay que planificar: renovar el cifrado de pagos y datos de clientes antes de 2027.`,
    ],
    whyLabel: `Qu\u00e9 significa para nosotros`,
    backstageTitle: `Fuera de esta edici\u00f3n`,
    notes: [],
  },
  excluded: [
    { title: `Interoperable Context`, reason: `Acuerdo sobre est\u00e1ndares t\u00e9cnicos entre proveedores de agentes; su impacto llega a negocio de forma indirecta.` },
    { title: `Qwen4-35B-A3B`, reason: `Modelo abierto para equipos de ingenier\u00eda que lo instalan en servidores propios; sin uso directo para negocio.` },
  ],
  items: [
    {
      id: 'nano-banana-3', number: '01', date: `8 dic`, house: `Google`, tag: `Creatividad`, tone: 'sand', priority: { impact: 'high', horizon: 'now' },
      title: `Campa\u00f1as y fichas de producto en minutos, con los colores exactos de la marca`,
      summary: `Google ha presentado una herramienta de creaci\u00f3n de im\u00e1genes que separa una foto en piezas (fondo, prenda y texto) para cambiar cada una por separado, respetando los colores y las tipograf\u00edas corporativas. Ya est\u00e1 en Gemini y Google Ads, y est\u00e1 llegando a Adobe y Figma, las herramientas que ya usan los equipos creativos.`,
      why: `Adaptar una misma campa\u00f1a a cada canal, pa\u00eds o temporada costar\u00e1 menos tiempo y dinero. Ojo: cada imagen lleva una marca invisible de IA, pero no basta; si una imagen puede pasar por real y confundir, la ley europea de IA obliga a avisarlo de forma visible.`,
      blocks: [{ kind: 'list', title: `Qui\u00e9n puede aprovecharlo`, ordered: false, items: [
        `Marketing y equipos creativos: adaptar campa\u00f1as a cada canal y mercado.`,
        `E-commerce: variantes de color y fondos para fichas de producto.`,
        `Legal: definir cu\u00e1ndo hay que avisar de que una imagen est\u00e1 hecha con IA.`,
      ] }, { kind: 'scale', title: `Valoraci\u00f3n`, items: [{ label: `Impacto`, level: 3, levelLabel: `Alto` }, { label: `Esfuerzo`, level: 1, levelLabel: `Bajo` }, { label: `Urgencia`, level: 3, levelLabel: `Alta` }], note: `Responsable: Marketing y Legal \u00b7 Valoraci\u00f3n editorial, no dato de la fuente.` }],
      url: 'https://blog.google/innovation-and-ai/models-and-research/gemini-models/nano-banana-3/', source: `Google Blog`,
    },
    {
      id: 'gemini-agent-minis', number: '02', date: `9 dic`, house: `Google`, tag: `Productividad`, tone: 'sage', priority: { impact: 'medium', horizon: 'now' },
      title: `Asistentes digitales que trabajan como un compa\u00f1ero m\u00e1s del equipo`,
      summary: `Desde el 9 de diciembre Google empieza a ofrecer en todo el mundo, de forma escalonada, asistentes de IA dentro de Gmail, Docs, Hojas de c\u00e1lculo y Chat que preparan informes, resumen correos y hacen seguimiento de tareas. Los minis de equipo, a\u00fan en fase de prueba, tienen su propio correo como un empleado m\u00e1s, empiezan sin acceso a datos privados y piden aprobaci\u00f3n humana antes de acciones sensibles.`,
      why: `Oportunidad para automatizar tareas repetitivas en compras, planificaci\u00f3n o atenci\u00f3n al cliente, controlando a qu\u00e9 datos acceden.`,
      blocks: [{ kind: 'list', title: `Qui\u00e9n puede aprovecharlo`, ordered: false, items: [
        `Compras y planificaci\u00f3n: informes de ventas y stock preparados cada semana.`,
        `Atenci\u00f3n al cliente: res\u00famenes de consultas y seguimiento de casos.`,
        `Direcci\u00f3n: res\u00famenes de correos y reuniones para decidir antes.`,
      ] }, { kind: 'scale', title: `Valoraci\u00f3n`, items: [{ label: `Impacto`, level: 2, levelLabel: `Medio` }, { label: `Esfuerzo`, level: 2, levelLabel: `Medio` }, { label: `Urgencia`, level: 2, levelLabel: `Media` }], note: `Responsable: Operaciones y Tecnolog\u00eda \u00b7 Valoraci\u00f3n editorial, no dato de la fuente.` }],
      url: 'https://cloud.google.com/blog/products/ai-machine-learning/whats-new-gemini-agent', source: `Google Cloud Blog`,
    },
    {
      id: 'android-xr-eyewear', number: '03', date: `10 dic`, house: `Gentle Monster \u00b7 Warby Parker`, tag: `Retail y marca`, tone: 'graphite', priority: { impact: 'medium', horizon: 'later' },
      title: `La moda entra en la IA: gafas inteligentes que venden las marcas de gafas`,
      summary: `Samsung y Google lanzan unas gafas con asistente de voz, c\u00e1mara y traducci\u00f3n simult\u00e1nea, dise\u00f1adas y vendidas por Gentle Monster y Warby Parker. Son las marcas de moda, y no la tecnol\u00f3gica, quienes llevan el producto al cliente: la tecnolog\u00eda se vende cada vez m\u00e1s por dise\u00f1o y marca.`,
      why: `Abre la puerta a colaboraciones de marca y a nuevas formas de atender al cliente en tienda.`,
      blocks: [{ kind: 'facts', title: `Precios y disponibilidad`, items: [
        { label: `Warby Parker \u00b7 EE. UU.`, value: `Desde 395 $` },
        { label: `Gentle Monster \u00b7 EE. UU.`, value: `De 449 a 489 $` },
        { label: `Gentle Monster \u00b7 Corea del Sur`, value: `De 650.000 a 700.000 \u20a9` },
      ], note: `A la venta desde el 10 de diciembre. Por ahora no se venden en Europa.` }, { kind: 'scale', title: `Valoraci\u00f3n`, items: [{ label: `Impacto`, level: 2, levelLabel: `Medio` }, { label: `Esfuerzo`, level: 3, levelLabel: `Alto` }, { label: `Urgencia`, level: 1, levelLabel: `Baja` }], note: `Responsable: Retail y Marca \u00b7 Valoraci\u00f3n editorial, no dato de la fuente.` }],
      url: 'https://www.androidauthority.com/samsung-android-xr-smart-glasses-us-sale-3744945/', source: `Android Authority`,
    },
    {
      id: 'pqc-openai-anthropic', number: '04', date: `5 dic`, house: `OpenAI \u00b7 Anthropic`, tag: `Riesgo`, tone: 'oxblood', priority: { impact: 'high', horizon: 'mid' },
      title: `Aviso de seguridad: toca revisar c\u00f3mo protegemos los pagos y los datos de clientes`,
      summary: `OpenAI y Anthropic, dos de las principales empresas de IA, cuentan que sus modelos m\u00e1s avanzados han encontrado puntos d\u00e9biles en parte del cifrado que protege internet. Aseguran que no hay una amenaza inmediata, pero han adelantado a 2027 la renovaci\u00f3n de su propia seguridad.`,
      why: `La confianza del cliente y la seguridad de la venta online dependen de ello; requiere presupuesto y un hueco en la hoja de ruta.`,
      blocks: [{ kind: 'list', title: `Qu\u00e9 pedir a tecnolog\u00eda`, ordered: true, items: [
        `Un mapa de d\u00f3nde se usa cifrado en la web, la app y los pagos.`,
        `Saber qu\u00e9 proveedores (pagos, nube) ya tienen plan para 2027.`,
        `Reservar presupuesto y un hueco en la hoja de ruta para la actualizaci\u00f3n.`,
      ] }, { kind: 'scale', title: `Valoraci\u00f3n`, items: [{ label: `Impacto`, level: 3, levelLabel: `Alto` }, { label: `Esfuerzo`, level: 3, levelLabel: `Alto` }, { label: `Urgencia`, level: 2, levelLabel: `Media` }], note: `Responsable: Tecnolog\u00eda y Finanzas \u00b7 Valoraci\u00f3n editorial, no dato de la fuente.` }],
      url: 'https://openai.com/index/joint-statement-recent-advances-cryptography/', source: `OpenAI`,
    },
  ],
};
