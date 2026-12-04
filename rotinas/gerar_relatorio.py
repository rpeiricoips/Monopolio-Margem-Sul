"""Gera o relatório do projeto em português num PDF bem apresentado."""

from pathlib import Path
from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER
from reportlab.lib.pagesizes import A4, landscape
from reportlab.lib.styles import ParagraphStyle
from reportlab.platypus import (
    BaseDocTemplate,
    Frame,
    NextPageTemplate,
    PageBreak,
    PageTemplate,
    Paragraph,
    Spacer,
    Table,
    TableStyle,
)
from reportlab.platypus.flowables import Flowable


RAIZ = Path(__file__).resolve().parents[1]
SAIDA = RAIZ / "entregaveis" / "pdf" / "relatorio-monopolio-margem-sul.pdf"
COR_TURQUESA = colors.HexColor("#287E76")
COR_ESCURO = colors.HexColor("#183B3C")
COR_TEXTO = colors.HexColor("#25352F")
COR_SECUNDARIA = colors.HexColor("#687871")
COR_CLARA = colors.HexColor("#F1F5F2")
COR_LINHA = colors.HexColor("#D8E2DB")
COR_BRANCA = colors.white


def registar_fontes():
    # As fontes WinAnsi padrão mantêm o texto português pesquisável nos leitores de PDF.
    return "Helvetica", "Helvetica-Bold"


FONTE, FONTE_NEGRITO = registar_fontes()


def criar_estilos():
    estilos = {
        "eyebrow": ParagraphStyle("Eyebrow", fontName=FONTE_NEGRITO, fontSize=8, leading=11, textColor=COR_TURQUESA, spaceAfter=6),
        "cover_title": ParagraphStyle("CoverTitle", fontName=FONTE_NEGRITO, fontSize=34, leading=39, textColor=COR_ESCURO, spaceAfter=8),
        "cover_subtitle": ParagraphStyle("CoverSubtitle", fontName=FONTE, fontSize=13, leading=18, textColor=COR_SECUNDARIA, spaceAfter=12),
        "h1": ParagraphStyle("Heading1Custom", fontName=FONTE_NEGRITO, fontSize=22, leading=27, textColor=COR_ESCURO, spaceBefore=2, spaceAfter=12, keepWithNext=True),
        "h2": ParagraphStyle("Heading2Custom", fontName=FONTE_NEGRITO, fontSize=13, leading=17, textColor=COR_TURQUESA, spaceBefore=9, spaceAfter=6, keepWithNext=True),
        "body": ParagraphStyle("BodyCustom", fontName=FONTE, fontSize=9.2, leading=14, textColor=COR_TEXTO, spaceAfter=7),
        "body_small": ParagraphStyle("BodySmall", fontName=FONTE, fontSize=8.3, leading=12, textColor=COR_TEXTO, spaceAfter=5),
        "bullet": ParagraphStyle("BulletCustom", fontName=FONTE, fontSize=8.8, leading=13, textColor=COR_TEXTO, leftIndent=13, firstLineIndent=-9, spaceAfter=4),
        "caption": ParagraphStyle("CaptionCustom", fontName=FONTE, fontSize=8, leading=11, textColor=COR_SECUNDARIA, alignment=TA_CENTER, spaceBefore=5, spaceAfter=8),
        "cell": ParagraphStyle("TableCell", fontName=FONTE, fontSize=7.7, leading=10, textColor=COR_TEXTO),
        "cell_bold": ParagraphStyle("TableCellBold", fontName=FONTE_NEGRITO, fontSize=7.7, leading=10, textColor=COR_ESCURO),
        "callout": ParagraphStyle("Callout", fontName=FONTE, fontSize=9.4, leading=14, textColor=COR_ESCURO, spaceAfter=0),
        "center": ParagraphStyle("Centered", fontName=FONTE, fontSize=9, leading=12, textColor=COR_SECUNDARIA, alignment=TA_CENTER),
        "small_link": ParagraphStyle("SmallLink", fontName=FONTE, fontSize=7.5, leading=10, textColor=COR_TURQUESA, spaceAfter=4),
    }
    return estilos


ESTILOS_PARAGRAFO = criar_estilos()


def paragrafo(texto, estilo="body"):
    return Paragraph(texto, ESTILOS_PARAGRAFO[estilo])


def marcador(texto):
    return paragrafo("- " + texto, "bullet")


def tabela_formatada(linhas, larguras, cabecalho=True, repetir_linhas=1):
    tabela = Table(linhas, colWidths=larguras, repeatRows=repetir_linhas if cabecalho else 0, hAlign="LEFT")
    comandos = [
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("LEFTPADDING", (0, 0), (-1, -1), 7),
        ("RIGHTPADDING", (0, 0), (-1, -1), 7),
        ("TOPPADDING", (0, 0), (-1, -1), 6),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 6),
        ("GRID", (0, 0), (-1, -1), 0.35, COR_LINHA),
        ("ROWBACKGROUNDS", (0, 1 if cabecalho else 0), (-1, -1), [COR_BRANCA, COR_CLARA]),
    ]
    if cabecalho:
        comandos.extend([
            ("BACKGROUND", (0, 0), (-1, 0), colors.HexColor("#E2EFE8")),
            ("TEXTCOLOR", (0, 0), (-1, 0), COR_BRANCA),
            ("TOPPADDING", (0, 0), (-1, 0), 8),
            ("BOTTOMPADDING", (0, 0), (-1, 0), 8),
        ])
    tabela.setStyle(TableStyle(comandos))
    return tabela


def seta(tela, x1, y1, x2, y2, cor=COR_SECUNDARIA, width=0.8, tracejada=False, ponta_aberta=False):
    tela.saveState()
    tela.setStrokeColor(cor)
    tela.setFillColor(cor)
    tela.setLineWidth(width)
    if tracejada:
        tela.setDash(3, 2)
    tela.line(x1, y1, x2, y2)
    tela.setDash()
    dx, dy = x2 - x1, y2 - y1
    comprimento = (dx * dx + dy * dy) ** 0.5 or 1
    ux, uy = dx / comprimento, dy / comprimento
    tamanho = 5
    bx, by = x2 - ux * tamanho, y2 - uy * tamanho
    px, py = -uy * tamanho * 0.62, ux * tamanho * 0.62
    caminho = tela.beginPath()
    caminho.moveTo(x2, y2)
    caminho.lineTo(bx + px, by + py)
    caminho.lineTo(bx - px, by - py)
    caminho.close()
    if ponta_aberta:
        tela.setFillColor(COR_BRANCA)
        tela.drawPath(caminho, stroke=1, fill=1)
    else:
        tela.drawPath(caminho, stroke=0, fill=1)
    tela.restoreState()


def caixa_classe(tela, x, y, width, height, titulo, detalhes=(), abstrata=False, fill=COR_BRANCA, tamanho_titulo=8.0):
    tela.saveState()
    tela.setFillColor(fill)
    tela.setStrokeColor(colors.HexColor("#9BB9AA"))
    tela.setLineWidth(0.8)
    tela.roundRect(x, y, width, height, 5, stroke=1, fill=1)
    tela.setFillColor(COR_ESCURO)
    tela.setFont(FONTE_NEGRITO if not abstrata else FONTE, tamanho_titulo)
    rotulo = titulo
    tela.drawCentredString(x + width / 2, y + height - 13, rotulo)
    if detalhes:
        tela.setStrokeColor(COR_LINHA)
        tela.line(x + 5, y + height - 18, x + width - 5, y + height - 18)
        tela.setFillColor(COR_SECUNDARIA)
        tela.setFont(FONTE, 6.8)
        for indice, detail in enumerate(detalhes[:3]):
            tela.drawString(x + 7, y + height - 29 - 9 * indice, detail)
    tela.restoreState()


class IlustracaoCapa(Flowable):
    def wrap(self, avail_width, avail_height):
        self.width, self.height = avail_width, 210
        return self.width, self.height

    def draw(self):
        c = self.canv
        c.saveState()
        c.setFillColor(COR_ESCURO)
        c.roundRect(0, 0, self.width, self.height, 18, fill=1, stroke=0)
        c.setFillColor(colors.HexColor("#24595A"))
        rio = c.beginPath()
        rio.moveTo(0, 42)
        rio.curveTo(self.width * 0.20, 105, self.width * 0.37, 6, self.width * 0.57, 65)
        rio.curveTo(self.width * 0.75, 122, self.width * 0.88, 36, self.width, 91)
        rio.lineTo(self.width, 0)
        rio.lineTo(0, 0)
        rio.close()
        c.drawPath(rio, fill=1, stroke=0)
        c.setStrokeColor(colors.HexColor("#79B9A5"))
        c.setLineWidth(2)
        for offset in (0, 14, 28):
            c.bezier(22, 58 + offset, self.width * 0.24, 126 + offset, self.width * 0.42, 23 + offset, self.width * 0.58, 74 + offset)
        c.setFillColor(colors.HexColor("#D9EBCF"))
        c.circle(self.width - 94, self.height - 76, 27, fill=1, stroke=0)
        c.setFillColor(COR_TURQUESA)
        c.setFont(FONTE_NEGRITO, 10)
        c.drawString(27, self.height - 36, "UM PERCURSO PELA MARGEM DO TEJO")
        c.setFillColor(COR_BRANCA)
        c.setFont(FONTE_NEGRITO, 16)
        c.drawString(27, self.height - 65, "Compra. Constrói. Continua em jogo.")
        c.setFillColor(colors.HexColor("#D4E6DD"))
        c.setFont(FONTE, 9)
        c.drawString(27, self.height - 84, "Localidades, praias, cartas e transportes da região.")
        for i, rotulo in enumerate(("C", "A", "S")):
            x = self.width - 156 + i * 39
            c.setFillColor(COR_BRANCA)
            c.roundRect(x, 27, 30, 30, 6, fill=1, stroke=0)
            c.setFillColor(COR_TURQUESA)
            c.setFont(FONTE_NEGRITO, 12)
            c.drawCentredString(x + 15, 37, rotulo)
        c.restoreState()


class DiagramaClasses(Flowable):
    def wrap(self, avail_width, avail_height):
        self.width, self.height = avail_width, 425
        return self.width, self.height

    def draw(self):
        c = self.canv
        c.saveState()
        left_w = self.width * 0.445
        gap = 12
        right_x = left_w + gap
        right_w = self.width - right_x
        c.setFillColor(COR_CLARA)
        c.roundRect(0, 0, left_w, self.height, 9, fill=1, stroke=0)
        c.roundRect(right_x, 0, right_w, self.height, 9, fill=1, stroke=0)
        c.setFillColor(COR_TURQUESA)
        c.setFont(FONTE_NEGRITO, 9)
        c.drawString(12, self.height - 17, "CAMADAS E ASSOCIAÇÕES")
        c.drawString(right_x + 12, self.height - 17, "HERANÇA E POLIMORFISMO")

        # Camadas da aplicação e do controlo.
        caixa_classe(c, 105, 365, 100, 35, "AplicacaoPrincipal", fill=COR_BRANCA)
        caixa_classe(c, 25, 305, 105, 38, "EcraInicial", ["configura jogadores"])
        caixa_classe(c, 190, 305, 105, 38, "EcraJogo", ["atualiza a interface"])
        caixa_classe(c, 198, 240, 118, 40, "ControladorJogo", ["liga a interface ao modelo"])
        caixa_classe(c, 35, 240, 112, 40, "ArmazenamentoRecorde", ["grava o recorde"])
        caixa_classe(c, 201, 168, 130, 46, "SessaoJogo", ["turnos e regras", "estado da partida"])
        caixa_classe(c, 15, 168, 86, 42, "NivelDificuldade", ["fatores económicos"])
        caixa_classe(c, 112, 168, 81, 42, "LancadorDados", ["dois dados"])
        caixa_classe(c, 20, 95, 85, 42, "Tabuleiro", ["40 casas"])
        caixa_classe(c, 127, 95, 87, 42, "CasaTabuleiro", ["resolver()"], abstrata=True)
        caixa_classe(c, 236, 95, 85, 42, "Jogador", ["dinheiro e bens"])
        seta(c, 155, 365, 77, 343)
        seta(c, 155, 365, 243, 343)
        seta(c, 242, 305, 242, 280)
        seta(c, 198, 260, 147, 260)
        seta(c, 257, 240, 266, 214)
        seta(c, 220, 168, 62, 137)
        seta(c, 295, 168, 278, 137)
        seta(c, 220, 189, 101, 189)
        seta(c, 201, 178, 193, 178)
        seta(c, 105, 116, 127, 116)
        c.setFillColor(COR_SECUNDARIA)
        c.setFont(FONTE, 6.2)
        c.drawString(12, 73, "Composição: sessão + tabuleiro, jogadores e lançador.")
        c.drawString(12, 62, "O tabuleiro contém 40 casas; a sessão depende do nível e das ações.")

        # Hierarquias do domínio. Os triângulos vazios representam herança.
        bx = right_x
        center = bx + right_w / 2
        caixa_classe(c, center - 65, 360, 130, 39, "CasaTabuleiro", ["resolver(partida, jogador)"], abstrata=True, fill=COR_BRANCA)
        caixa_classe(c, bx + 22, 290, 126, 42, "CasaPropriedade", ["preço, renda, dono, nível"])
        caixa_classe(c, bx + right_w - 148, 290, 126, 42, "CasaAcao", ["casa não comprável"], abstrata=True)
        seta(c, bx + 85, 332, center - 15, 360, ponta_aberta=True)
        seta(c, bx + right_w - 85, 332, center + 15, 360, ponta_aberta=True)
        c.setStrokeColor(COR_SECUNDARIA)
        c.line(bx + right_w - 85, 290, bx + right_w - 85, 264)
        c.line(bx + 30, 264, bx + right_w - 30, 264)
        tipos_de_acao = ["CasaCarta", "CasaTaxa", "CasaInicio", "CasaEstacionamento", "CasaPrisao", "CasaVaiParaPrisao"]
        for indice, titulo in enumerate(tipos_de_acao):
            x = bx + 16 + indice * 65
            y = 195
            caixa_classe(c, x, y, 60, 38, titulo, tamanho_titulo=5.9)
            c.line(x + 30, y + 38, x + 30, 264)
        seta(c, bx + right_w - 85, 264, bx + right_w - 85, 290, ponta_aberta=True)
        caixa_classe(c, center - 55, 110, 110, 40, "CartaJogo", ["aplicar(partida, jogador)"], abstrata=True)
        tipos_de_carta = [
            ("CartaMonetaria", bx + 18), ("CartaDeslocacao", bx + 137), ("CartaEncargoPropriedade", bx + 256)
        ]
        for titulo, x in tipos_de_carta:
            caixa_classe(c, x, 45, 105, 38, titulo, tamanho_titulo=7.1)
            seta(c, x + 52, 83, center, 110, ponta_aberta=True)
        caixa_classe(c, bx + right_w - 128, 117, 102, 36, "BaralhoCartas", tamanho_titulo=7.5)
        seta(c, bx + 67, 195, bx + right_w - 77, 153, tracejada=True)
        seta(c, bx + right_w - 128, 135, center + 55, 132, tracejada=True)
        c.setFillColor(COR_SECUNDARIA)
        c.setFont(FONTE, 6.2)
        c.drawString(bx + 12, 13, "CasaCarta usa BaralhoCartas; cada subtipo implementa um efeito próprio.")
        c.restoreState()


class EsbocoInterface(Flowable):
    def wrap(self, avail_width, avail_height):
        self.width, self.height = avail_width, 355
        return self.width, self.height

    def draw(self):
        c = self.canv
        c.saveState()
        w, h = self.width, self.height
        c.setFillColor(colors.HexColor("#F3F5F1"))
        c.roundRect(0, 0, w, h, 10, fill=1, stroke=0)
        c.setFillColor(COR_ESCURO)
        c.setFont(FONTE_NEGRITO, 8)
        c.drawString(12, h - 17, "MONOPÓLIO  /  MARGEM SUL")
        c.setFillColor(colors.HexColor("#DEEBE4"))
        c.roundRect(156, h - 24, 51, 14, 7, fill=1, stroke=0)
        c.setFillColor(COR_TURQUESA)
        c.setFont(FONTE_NEGRITO, 6)
        c.drawCentredString(181.5, h - 20, "PASSEIO")

        # Perímetro do tabuleiro e área de jogo central.
        tabuleiro_x, tabuleiro_y, tabuleiro_largura, tabuleiro_altura = 10, 15, w * 0.64, h - 42
        c.setFillColor(colors.HexColor("#DFE8E2"))
        c.roundRect(tabuleiro_x, tabuleiro_y, tabuleiro_largura, tabuleiro_altura, 5, fill=1, stroke=0)
        margem_interna = 25
        casa_largura = (tabuleiro_largura - 2 * margem_interna) / 8
        casa_altura = (tabuleiro_altura - 2 * margem_interna) / 8
        labels = ["Quinta Anjo", "Setúbal", "Palmela", "Montijo", "Moita", "Barreiro", "Seixal", "Amora"]
        cores_por_grupo = ["#6799D2", "#6799D2", "#6799D2", "#E8D35B", "#F39A54", "#F39A54", "#E88AA8", "#E88AA8"]
        for i in range(8):
            x = tabuleiro_x + margem_interna + i * casa_largura
            for y in (tabuleiro_y + 4, tabuleiro_y + tabuleiro_altura - casa_altura - 4):
                c.setFillColor(COR_BRANCA)
                c.setStrokeColor(COR_LINHA)
                c.rect(x, y, casa_largura - 1, casa_altura, fill=1, stroke=1)
                c.setFillColor(colors.HexColor(cores_por_grupo[i]))
                c.rect(x, y + casa_altura - 5, casa_largura - 1, 5, fill=1, stroke=0)
                c.setFillColor(COR_TEXTO)
                c.setFont(FONTE_NEGRITO, 5.1)
                c.drawCentredString(x + (casa_largura - 1) / 2, y + casa_altura / 2 - 2, labels[i])
        for i in range(6):
            y = tabuleiro_y + margem_interna + i * casa_altura
            for x in (tabuleiro_x + 4, tabuleiro_x + tabuleiro_largura - casa_largura - 4):
                c.setFillColor(COR_BRANCA)
                c.setStrokeColor(COR_LINHA)
                c.rect(x, y, casa_largura, casa_altura - 1, fill=1, stroke=1)
                c.setFillColor(colors.HexColor("#DCE5DF"))
                c.rect(x, y + casa_altura - 6, casa_largura, 5, fill=1, stroke=0)
                c.setFillColor(COR_TEXTO)
                c.setFont(FONTE_NEGRITO, 5.2)
                c.drawCentredString(x + casa_largura / 2, y + casa_altura / 2 - 2, "Carta" if i % 3 == 0 else "Localidade")
        c.setFillColor(colors.HexColor("#EDF4EF"))
        c.rect(tabuleiro_x + margem_interna, tabuleiro_y + margem_interna, tabuleiro_largura - 2 * margem_interna, tabuleiro_altura - 2 * margem_interna, fill=1, stroke=0)
        c.setFillColor(COR_TURQUESA)
        c.setFont(FONTE_NEGRITO, 10)
        c.drawCentredString(tabuleiro_x + tabuleiro_largura / 2, tabuleiro_y + tabuleiro_altura * .62, "MARGEM SUL")
        c.setFillColor(COR_ESCURO)
        c.setFont(FONTE_NEGRITO, 15)
        c.drawCentredString(tabuleiro_x + tabuleiro_largura / 2, tabuleiro_y + tabuleiro_altura * .49, "Turno: Inês")
        c.setFillColor(COR_SECUNDARIA)
        c.setFont(FONTE, 7)
        c.drawCentredString(tabuleiro_x + tabuleiro_largura / 2, tabuleiro_y + tabuleiro_altura * .40, "Dois dados · 40 casas · cartas")

        # Painel lateral com estado, ações, recorde e histórico.
        sx = tabuleiro_x + tabuleiro_largura + 12
        sw = w - sx - 10
        c.setFillColor(COR_BRANCA)
        c.setStrokeColor(COR_LINHA)
        c.roundRect(sx, h - 126, sw, 100, 9, fill=1, stroke=1)
        c.setFillColor(COR_ESCURO)
        c.setFont(FONTE_NEGRITO, 13)
        c.drawString(sx + 12, h - 47, "Inês")
        c.setFillColor(COR_SECUNDARIA)
        c.setFont(FONTE, 7)
        c.drawString(sx + 12, h - 61, "Ronda 4 · Casa atual: Amora")
        c.setFillColor(COR_CLARA)
        c.roundRect(sx + 10, h - 111, (sw - 27) / 2, 38, 5, fill=1, stroke=0)
        c.roundRect(sx + 17 + (sw - 27) / 2, h - 111, (sw - 27) / 2, 38, 5, fill=1, stroke=0)
        c.setFillColor(COR_SECUNDARIA)
        c.setFont(FONTE_NEGRITO, 5.8)
        c.drawString(sx + 16, h - 88, "DINHEIRO")
        c.drawString(sx + 23 + (sw - 27) / 2, h - 88, "PATRIMÓNIO")
        c.setFillColor(COR_ESCURO)
        c.setFont(FONTE_NEGRITO, 8)
        c.drawString(sx + 16, h - 103, "1 240 €")
        c.drawString(sx + 23 + (sw - 27) / 2, h - 103, "1 920 €")

        action_y = 98
        c.setFillColor(COR_BRANCA)
        c.setStrokeColor(COR_LINHA)
        c.roundRect(sx, action_y, sw, 122, 9, fill=1, stroke=1)
        c.setFillColor(COR_SECUNDARIA)
        c.setFont(FONTE_NEGRITO, 6)
        c.drawString(sx + 12, action_y + 101, "DADOS  ·  3 + 5 = 8")
        for j, rotulo in enumerate(("Lançar os dados", "Comprar propriedade", "Construir melhoria")):
            y = action_y + 74 - j * 27
            c.setFillColor(COR_TURQUESA if j == 0 else colors.HexColor("#E8F1ED"))
            c.roundRect(sx + 10, y, sw - 20, 21, 5, fill=1, stroke=0)
            c.setFillColor(COR_BRANCA if j == 0 else COR_TURQUESA)
            c.setFont(FONTE_NEGRITO, 6.4)
            c.drawCentredString(sx + sw / 2, y + 7, rotulo)

        record_y = 8
        c.setFillColor(COR_ESCURO)
        c.roundRect(sx, record_y, sw, 82, 9, fill=1, stroke=0)
        c.setFillColor(colors.HexColor("#9BD5BF"))
        c.setFont(FONTE_NEGRITO, 6)
        c.drawString(sx + 11, record_y + 73, "RECORDE MÁXIMO")
        c.setFillColor(COR_BRANCA)
        c.setFont(FONTE_NEGRITO, 9)
        c.drawString(sx + 11, record_y + 56, "Inês  ·  2 350 €")
        c.setFillColor(colors.HexColor("#D4E6DD"))
        c.setFont(FONTE, 5.8)
        c.drawString(sx + 11, record_y + 34, "HISTÓRICO")
        c.drawString(sx + 11, record_y + 20, "Inês chegou a Amora. Rui pagou renda.")
        c.restoreState()


def desenhar_pagina(tela, documento):
    tela.saveState()
    page_width, page_height = tela._pagesize
    if documento.page > 1:
        tela.setStrokeColor(COR_LINHA)
        tela.setLineWidth(0.5)
        tela.line(documento.leftMargin, page_height - 31, page_width - documento.rightMargin, page_height - 31)
        tela.setFont(FONTE_NEGRITO, 7.5)
        tela.setFillColor(COR_TURQUESA)
        tela.drawString(documento.leftMargin, page_height - 24, "MONOPÓLIO DA MARGEM SUL")
        tela.setFont(FONTE, 7.5)
        tela.setFillColor(COR_SECUNDARIA)
        tela.drawRightString(page_width - documento.rightMargin, 20, f"Projeto POO 2026/27  |  Página {documento.page}")
    tela.restoreState()


def construir_conteudo():
    conteudo = []
    conteudo.extend([
        paragrafo("PROGRAMAÇÃO ORIENTADA POR OBJETOS  |  2026/27", "eyebrow"),
        paragrafo("Monopólio da<br/>Margem Sul", "cover_title"),
        paragrafo("Um jogo de tabuleiro em Java e JavaFX, com localidades, cartas e dados da margem sul do Tejo.", "cover_subtitle"),
        IlustracaoCapa(),
        Spacer(1, 19),
    ])
    metadados = [
        [paragrafo("UNIDADE CURRICULAR", "eyebrow"), paragrafo("AUTORES", "eyebrow"), paragrafo("TECNOLOGIA", "eyebrow")],
        [paragrafo("Programação Orientada por Objetos", "body_small"), paragrafo("A indicar pelo grupo", "body_small"), paragrafo("Java 21  |  JavaFX", "body_small")],
    ]
    conteudo.append(tabela_formatada(metadados, [178, 150, 150], cabecalho=False))
    conteudo.extend([Spacer(1, 14), paragrafo("Relatório do projeto", "body_small")])

    conteudo.extend([PageBreak(), paragrafo("1. Descrição do jogo", "h1")])
    nota = Table([[paragrafo("<b>Objetivo</b><br/>Comprar propriedades, cobrar rendas e continuar solvente. Vence o último jogador ainda em jogo.", "callout")]], colWidths=[492])
    nota.setStyle(TableStyle([("BACKGROUND", (0, 0), (-1, -1), colors.HexColor("#E2EFE8")), ("BOX", (0, 0), (-1, -1), 0, COR_BRANCA), ("LEFTPADDING", (0, 0), (-1, -1), 12), ("RIGHTPADDING", (0, 0), (-1, -1), 12), ("TOPPADDING", (0, 0), (-1, -1), 11), ("BOTTOMPADDING", (0, 0), (-1, -1), 11)]))
    conteudo.extend([nota, Spacer(1, 12), paragrafo("Monopólio da Margem Sul é uma adaptação académica do género Monopólio para duas a quatro pessoas no mesmo computador. Cada jogador lança dois dados, move o peão e resolve o efeito da casa. As propriedades representam localidades e transportes da região; as cartas introduzem acontecimentos que podem alterar dinheiro ou posição.")])
    conteudo.append(paragrafo("Regras de uma partida", "h2"))
    regras = [
        "A partida começa com 1 800 € no nível Passeio ou 1 400 € no nível Desafio.",
        "Ao passar pelo Início, o jogador recebe 200 €. Os dados determinam o movimento em cada turno.",
        "Uma propriedade sem dono pode ser comprada pelo participante que nela parar. A compra é opcional e exige saldo suficiente.",
        "Parar numa propriedade alheia cobra renda. Completar um grupo duplica a renda; melhorias equilibradas elevam-na até ao nível 3.",
        "As cartas da Margem e da Comunidade podem atribuir ou retirar dinheiro, cobrar um valor por propriedade ou deslocar o jogador.",
        "A casa Visita à Prisão é neutra. Vai para a Prisão desloca o peão para a posição 10. O jogador pode tentar lançar duplos durante três turnos ou pagar 50 € antes de lançar; depois da terceira tentativa falhada, paga a fiança e avança com esse lançamento.",
        "Uma dívida que não possa ser paga causa falência. As propriedades passam para o credor ou regressam ao banco; ganha o último jogador ativo.",
    ]
    conteudo.extend(marcador(item) for item in regras)
    conteudo.append(paragrafo("As ações de compra, melhoria, lançamento e fim de turno só ficam disponíveis quando o estado da sessão as permite. Campos vazios, nomes repetidos e nomes com mais de 18 caracteres são rejeitados no menu.", "body_small"))

    conteudo.extend([PageBreak(), paragrafo("2. Tabuleiro, dificuldade e pontuação", "h1")])
    conteudo.append(paragrafo("O percurso tem 40 casas e inclui 21 localidades e quatro propriedades de transporte. As outras casas incluem Início, cartas, taxas, estacionamento e prisão. O percurso representa a margem sul do Tejo, de Cacilhas e Almada até ao eixo Palmela-Setúbal, com travessias fluviais e ligações ferroviárias.", "body"))
    conteudo.append(paragrafo("Grupos de propriedades", "h2"))
    grupos = [
        [paragrafo("Grupo", "cell_bold"), paragrafo("Exemplos de casas", "cell_bold")],
        [paragrafo("Almada", "cell"), paragrafo("Cacilhas, Almada Velha", "cell")],
        [paragrafo("Praias", "cell"), paragrafo("Costa da Caparica, Trafaria, Fonte da Telha", "cell")],
        [paragrafo("Seixal", "cell"), paragrafo("Corroios, Amora, Seixal", "cell")],
        [paragrafo("Barreiro e Moita", "cell"), paragrafo("Barreiro, Lavradio, Moita", "cell")],
        [paragrafo("Montijo e Alcochete", "cell"), paragrafo("Montijo, Alcochete, Samouco, Afonsoeiro", "cell")],
        [paragrafo("Sesimbra e Azeitão", "cell"), paragrafo("Sesimbra, Azeitão, Quinta do Conde", "cell")],
        [paragrafo("Palmela e Setúbal", "cell"), paragrafo("Palmela, Setúbal, Pinhal Novo, Quinta do Anjo", "cell")],
        [paragrafo("Transportes", "cell"), paragrafo("Terminais fluviais, Fertagus e Comboios de Portugal", "cell")],
    ]
    conteudo.append(tabela_formatada(grupos, [148, 344]))
    conteudo.extend([Spacer(1, 12), paragrafo("Níveis de dificuldade", "h2")])
    dificuldade = [
        [paragrafo("Nível", "cell_bold"), paragrafo("Capital inicial", "cell_bold"), paragrafo("Rendas", "cell_bold"), paragrafo("Taxas e encargos", "cell_bold")],
        [paragrafo("Passeio", "cell"), paragrafo("1 800 €", "cell"), paragrafo("× 0,80", "cell"), paragrafo("× 0,75", "cell")],
        [paragrafo("Desafio", "cell"), paragrafo("1 400 €", "cell"), paragrafo("× 1,25", "cell"), paragrafo("× 1,20", "cell")],
    ]
    conteudo.append(tabela_formatada(dificuldade, [132, 120, 112, 128]))
    conteudo.extend([Spacer(1, 11), paragrafo("A pontuação é o património: dinheiro disponível + preço de compra das propriedades + metade do custo das melhorias. O recorde local regista o maior património atingido, nome do jogador, dificuldade e data. O ficheiro fica em <font name='Courier'>~/.monopolio-margem-sul/recorde.properties</font>. Os registos da versão anterior continuam a ser lidos.", "body_small")])

    conteudo.extend([NextPageTemplate("landscape"), PageBreak(), paragrafo("3. Diagrama de classes UML", "h1")])
    conteudo.append(paragrafo("O diagrama mostra a separação entre interface, controlo e modelo, as composições principais e as hierarquias que suportam o polimorfismo.", "body_small"))
    conteudo.append(DiagramaClasses())
    conteudo.append(paragrafo("As casas são resolvidas por <b>CasaTabuleiro.resolver</b>; as cartas aplicam o respetivo efeito por <b>CartaJogo.aplicar</b>. O diagrama PlantUML editável inclui também as entidades de estado e as multiplicidades.", "caption"))

    conteudo.extend([NextPageTemplate("portrait"), PageBreak(), paragrafo("4. Interface gráfica", "h1")])
    conteudo.append(paragrafo("O menu inicial configura dois a quatro jogadores, nomes e dificuldade e apresenta o recorde guardado. A janela de jogo organiza o tabuleiro à esquerda e a informação de turno à direita: dinheiro, património, casa atual, estado dos jogadores, recorde, histórico e ações disponíveis."))
    conteudo.append(EsbocoInterface())
    conteudo.append(paragrafo("Esboço da janela principal. Os peões e as cores das propriedades são atualizados após as ações; os botões de compra e construção só ficam ativos quando o jogador cumpre as regras.", "caption"))
    conteudo.append(paragrafo("Interação com cartas e dados", "h2"))
    conteudo.append(paragrafo("O botão Lançar os dados pode ser usado uma vez por turno. A soma dos dois resultados move o peão e ativa a casa de destino. Uma carta apresenta o respetivo texto no histórico e aplica o seu efeito ao modelo. Depois da resolução, o jogador pode comprar uma propriedade elegível, construir uma melhoria permitida ou terminar o turno.", "body_small"))

    conteudo.extend([PageBreak(), paragrafo("5. Organização e implementação", "h1")])
    conteudo.append(paragrafo("O projeto está dividido em três pacotes funcionais. <b>modelo</b> contém o domínio e as regras, sem dependência de JavaFX. <b>controlo</b> liga a interface à sessão e grava o recorde. <b>interfacegrafica</b> apresenta os dados e envia as ações ao controlador.", "body"))
    conteudo.append(paragrafo("Princípios de POO", "h2"))
    linhas_poo = [
        [paragrafo("Conceito", "cell_bold"), paragrafo("Aplicação no projeto", "cell_bold")],
        [paragrafo("Encapsulamento", "cell"), paragrafo("Campos privados e operações controladas em Jogador, CasaPropriedade e SessaoJogo; as coleções expostas são não modificáveis.", "cell")],
        [paragrafo("Herança", "cell"), paragrafo("CasaTabuleiro divide-se em CasaPropriedade e CasaAcao. CasaAcao tem tipos concretos para cartas, taxas, início, estacionamento e prisão.", "cell")],
        [paragrafo("Polimorfismo", "cell"), paragrafo("resolver() trata a chegada a cada tipo de casa; aplicar() executa o efeito de cada tipo de carta.", "cell")],
        [paragrafo("Modularidade", "cell"), paragrafo("Interface gráfica JavaFX, coordenação de ações e regras de domínio estão em pacotes separados.", "cell")],
        [paragrafo("Exceções", "cell"), paragrafo("A sessão rejeita ações inválidas com exceções de estado/argumento; a interface mostra uma mensagem. O acesso ao ficheiro do recorde trata falhas de leitura e escrita.", "cell")],
    ]
    conteudo.append(tabela_formatada(linhas_poo, [105, 387]))
    conteudo.append(paragrafo("Correspondência aos requisitos", "h2"))
    linhas_requisitos = [
        [paragrafo("Requisito", "cell_bold"), paragrafo("Onde", "cell_bold")],
        [paragrafo("Java e JavaFX", "cell"), paragrafo("AplicacaoPrincipal, EcraInicial, EcraJogo, EcraTabuleiro", "cell")],
        [paragrafo("Cartas e dados relevantes", "cell"), paragrafo("BaralhoCartas, CartaJogo e LancadorDados usados na progressão", "cell")],
        [paragrafo("Dois níveis; nova partida", "cell"), paragrafo("NivelDificuldade e menu de configuração", "cell")],
        [paragrafo("Pontuação atual e máxima", "cell"), paragrafo("Jogador.patrimonioLiquido e ArmazenamentoRecorde", "cell")],
        [paragrafo("Vitória e derrota", "cell"), paragrafo("Último jogador solvente; falência por dívida", "cell")],
        [paragrafo("Diagrama e JavaDoc", "cell"), paragrafo("documentacao/diagrama-classes.puml e comentários JavaDoc", "cell")],
    ]
    conteudo.append(tabela_formatada(linhas_requisitos, [175, 317]))

    conteudo.extend([Spacer(1, 8), paragrafo("6. Execução e âmbito", "h1")])
    conteudo.append(paragrafo("Requisitos: JDK 21 e Maven 3.9 ou superior. Na pasta do projeto, executar <font name='Courier'>mvn javafx:run</font>. Para compilar, <font name='Courier'>mvn clean package</font>; para gerar a documentação, <font name='Courier'>mvn javadoc:javadoc</font>, em <font name='Courier'>target/site/apidocs/</font>. Na primeira execução, Maven descarrega JavaFX e os plugins.", "body_small"))
    conteudo.append(paragrafo("O jogo é uma adaptação académica local. Inclui compra de propriedades, rendas, grupos, melhorias, cartas, dados, prisão, falência e vitória. Não implementa leilões, trocas negociadas, casas/hotéis da versão comercial nem adversários automáticos. Esta delimitação mantém as regras demonstráveis e o modelo de classes claro.", "body_small"))
    conteudo.append(paragrafo("Fontes de contexto geográfico", "h2"))
    conteudo.append(paragrafo("A Câmara Municipal de Palmela identifica a Junta de Freguesia de Quinta do Anjo; a Câmara Municipal do Montijo descreve a União das Freguesias de Montijo e Afonsoeiro. Estas fontes justificam a inclusão dos dois topónimos no tabuleiro.", "body_small"))
    conteudo.append(paragrafo('<link href="https://www.cm-palmela.pt/municipio/juntas-de-freguesia/quinta-do-anjo">Câmara Municipal de Palmela - Quinta do Anjo</link>', "small_link"))
    conteudo.append(paragrafo('<link href="https://www.mun-montijo.pt/municipio/freguesias/uniao-das-freguesias-de-montijo-e-afonsoeiro">Câmara Municipal do Montijo - Montijo e Afonsoeiro</link>', "small_link"))
    conteudo.append(paragrafo("Requisito documental: relatório académico sujeito a preenchimento dos autores e à revisão final do grupo.", "caption"))
    return conteudo


def gerar_pdf():
    SAIDA.parent.mkdir(parents=True, exist_ok=True)
    largura_pagina, altura_pagina = A4
    moldura_vertical = Frame(48, 42, largura_pagina - 96, altura_pagina - 86, leftPadding=0, rightPadding=0, topPadding=0, bottomPadding=0, id="portrait-frame")
    largura_paisagem, altura_paisagem = landscape(A4)
    moldura_horizontal = Frame(38, 37, largura_paisagem - 76, altura_paisagem - 76, leftPadding=0, rightPadding=0, topPadding=0, bottomPadding=0, id="landscape-frame")
    documento = BaseDocTemplate(str(SAIDA), pagesize=A4, leftMargin=48, rightMargin=48, topMargin=48, bottomMargin=42, title="Monopólio da Margem Sul - Relatório POO", author="Projeto de Programação Orientada por Objetos")
    documento.addPageTemplates([
        PageTemplate(id="portrait", pagesize=A4, frames=[moldura_vertical], onPage=desenhar_pagina),
        PageTemplate(id="landscape", pagesize=landscape(A4), frames=[moldura_horizontal], onPage=desenhar_pagina),
    ])
    documento.build(construir_conteudo())
    print(SAIDA)


if __name__ == "__main__":
    gerar_pdf()
