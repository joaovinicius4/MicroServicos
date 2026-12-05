"""Gera a arquitetura documentada em draw.io e SVG, sem dependências externas."""
from pathlib import Path
import html
import xml.etree.ElementTree as ET

OUT = Path(__file__).resolve().parent
nodes = [
    ('client', 440, 70, 300, 65, ['Cliente / Postman', 'Requisições HTTP'], False),
    ('gateway', 440, 190, 300, 70, ['API Gateway · :8090', 'Encaminha requisições · entrega 6'], True),
    ('identity', 40, 340, 300, 100, ['Identidade · :8092', 'Cadastro, login e permissões', 'Planejado · entrega 3'], True),
    ('bank', 440, 340, 300, 100, ['banking-service · :8091', 'Contas, saldo e histórico', 'Base de persistência presente'], False),
    ('notify', 840, 340, 300, 100, ['Notificações · :8093', 'Consome eventos e registra avisos', 'Planejado · entrega 4'], True),
    ('id_db', 40, 530, 300, 95, ['Banco de identidade', 'Usuários e credenciais', 'Dados exclusivos do serviço'], True),
    ('bank_db', 440, 530, 300, 95, ['PostgreSQL · bancoj_banking', 'accounts + ledger_entries', 'Flyway + JPA · presentes'], False),
    ('notify_db', 840, 530, 300, 95, ['Banco de notificações', 'Avisos e deduplicação', 'Dados exclusivos do serviço'], True),
    ('outbox', 440, 720, 300, 95, ['Publicador da Outbox', 'Lê eventos pendentes no banco', 'Planejado · entrega 4'], True),
    ('broker', 840, 720, 300, 95, ['RabbitMQ', 'Entrega e reentrega de eventos', 'Planejado · entrega 4'], True),
]
edges = [
 ('client','gateway',[(590,135),(590,190)],'HTTP'),
 ('gateway','identity',[(440,225),(190,225),(190,340)],'HTTP'),
 ('gateway','bank',[(590,260),(590,340)],'HTTP'),
 ('identity','id_db',[(190,440),(190,530)],'SQL'),
 ('bank','bank_db',[(590,440),(590,530)],'SQL / transação local'),
 ('notify','notify_db',[(990,440),(990,530)],'SQL'),
 ('bank_db','outbox',[(590,625),(590,720)],'Eventos pendentes'),
 ('outbox','broker',[(740,765),(840,765)],'Publica'),
 ('broker','notify',[(1140,765),(1170,765),(1170,390),(1140,390)],'Consome'),
]
notes = [
 'BANCO J — ARQUITETURA ATUAL E EVOLUÇÃO PLANEJADA',
 'Linha contínua nas caixas: base presente. Caixa tracejada: componente futuro. Setas: fluxo previsto.',
 'Transferência: débito + crédito + lançamentos + evento pendente em uma transação local (entregas 2 e 4).',
 'Outbox: tabela futura no banco bancário; o publicador é um papel do serviço, sem exigir outro microsserviço.',
 'Cada serviço controla seus dados. Bancos separados podem compartilhar uma instalação PostgreSQL.',
 'Autorização também no serviço responsável. Estratégia de tokens e contratos ainda serão definidos.',
 'Estado conferido em 03/12/2026: entidades, repositórios, migration e Compose presentes; fluxos HTTP não implementados.',
]
root = ET.Element('mxfile', host='app.diagrams.net')
diagram = ET.SubElement(root,'diagram',name='Arquitetura Banco J')
model = ET.SubElement(diagram,'mxGraphModel',dx='1200',dy='1100',grid='1',page='1',pageWidth='1240',pageHeight='1100')
r = ET.SubElement(model,'root')
ET.SubElement(r,'mxCell',id='0'); ET.SubElement(r,'mxCell',id='1',parent='0')
svg = ['<svg xmlns="http://www.w3.org/2000/svg" width="1240" height="1100" viewBox="0 0 1240 1100">', '<rect width="1240" height="1100" fill="white"/>', '<defs><marker id="arrow" markerWidth="10" markerHeight="10" refX="9" refY="3" orient="auto"><path d="M0,0 L9,3 L0,6" fill="none" stroke="black"/></marker></defs>']
def text(x,y,s,size=15,bold=False):
    svg.append(f'<text x="{x}" y="{y}" font-family="Arial,sans-serif" font-size="{size}" font-weight="{"bold" if bold else "normal"}" fill="black">{html.escape(s)}</text>')
def cell(id,value,x,y,w,h,style):
    c=ET.SubElement(r,'mxCell',id=id,value=value,style=style,vertex='1',parent='1')
    ET.SubElement(c,'mxGeometry',x=str(x),y=str(y),width=str(w),height=str(h),attrib={'as':'geometry'})
for id,x,y,w,h,lines,future in nodes:
    cell(id,'\n'.join(lines),x,y,w,h,'rounded=0;whiteSpace=wrap;html=0;fillColor=#FFFFFF;strokeColor=#000000;fontColor=#000000;fontSize=15;'+('dashed=1;' if future else ''))
    dash='stroke-dasharray="7 5"' if future else ''
    svg.append(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" fill="white" stroke="black" stroke-width="2" {dash}/>')
    for i,line in enumerate(lines): text(x+14,y+26+i*24,line,15,i==0)
for i,(source,target,points,label) in enumerate(edges):
    c=ET.SubElement(r,'mxCell',id=f'e{i}',value=label,source=source,target=target,parent='1',edge='1',style='edgeStyle=orthogonalEdgeStyle;rounded=0;html=0;endArrow=open;strokeColor=#000000;fontColor=#000000;labelBackgroundColor=#FFFFFF;')
    g=ET.SubElement(c,'mxGeometry',relative='1',attrib={'as':'geometry'})
    a=ET.SubElement(g,'Array',attrib={'as':'points'})
    for x,y in points[1:-1]: ET.SubElement(a,'mxPoint',x=str(x),y=str(y))
    svg.append(f'<polyline points="{" ".join(f"{x},{y}" for x,y in points)}" fill="none" stroke="black" stroke-width="1.5" marker-end="url(#arrow)"/>')
    x,y=points[0]; text(x+8,y+22,label,13)
for i,note in enumerate(notes):
    y=30 if i==0 else 850+(i-1)*34
    cell(f'n{i}',note,30,y-18,1180,28,'text;html=0;strokeColor=none;fillColor=none;align=left;fontColor=#000000;fontSize=14;')
    text(30,y,note,18 if i==0 else 14,i==0)
svg.append('</svg>')
ET.indent(root)
ET.ElementTree(root).write(OUT/'banco-j-arquitetura.drawio',encoding='utf-8',xml_declaration=True)
(OUT/'banco-j-arquitetura.svg').write_text('\n'.join(svg),encoding='utf-8')
for file in ['banco-j-arquitetura.drawio','banco-j-arquitetura.svg']:
    ET.parse(OUT/file)
    print(f'XML válido: {file}')
