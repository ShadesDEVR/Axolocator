package dev.axolocator.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.List;

public final class AxolocatorScreen extends Screen {
    private static final int PW=560, PH=430, RH=38;
    private int px,py,scroll;
    private EditBox searchBox;
    public AxolocatorScreen(){ super(Component.literal("Axolocator")); }

    private void text(GuiGraphicsExtractor g,String s,int x,int y,int c){ g.text(font,s,x,y,c); }
    private void button(GuiGraphicsExtractor g,String s,int x,int y,int w,int h,int color){
        g.fill(x,y,x+w,y+h,color);
        text(g,s,x+(w-font.width(s))/2,y+(h-9)/2,0xFFF0FAFF);
    }
    @Override protected void init(){
        px=Math.max(12,(width-Math.min(PW,width-24))/2);
        py=Math.max(12,(height-Math.min(PH,height-24))/2);
        int w=Math.min(PW,width-24);
        searchBox=new EditBox(font,px+20,py+60,w-40,22,Component.literal("Axolotl search"));
        searchBox.setMaxLength(80);
        searchBox.setHint(Component.literal("Try: axolotl, pink axolotl, blue axolotl, wild axolotl"));
        searchBox.setValue(AxolocatorClient.query());
        searchBox.setResponder(AxolocatorClient::setQuery);
        addRenderableWidget(searchBox);
        setFocused(searchBox);
        searchBox.setFocused(true);
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g){
        int w=Math.min(PW,width-24),h=Math.min(PH,height-24),x=px,y=py;
        g.fill(0,0,width,height,0x99030A12);
        g.fill(x,y,x+w,y+h,0xF0111D2A);
        g.fill(x,y,x+w,y+5,0xFF35D9CF);
        text(g,"AXOLOCATOR",x+20,y+17,0xFFFFFFFF);
        text(g,"AXOLOTL RADAR  ·  LIVE VARIANT TRACKING",x+20,y+35,0xFF8EA9C1);
        text(g,"Press = to open  ·  Change the key in Options > Controls",x+20,y+51,0xFF718BA3);

        button(g,"RESCAN",x+w-112,y+17,92,27,0xFF205A64);
        button(g,"SELECT ALL",x+20,y+92,92,27,0xFF24475A);
        button(g,"CLEAR SELECTION",x+120,y+92,126,27,0xFF24475A);
        button(g,AxolocatorClient.highlightsEnabled()?"HIGHLIGHTS ON":"HIGHLIGHTS OFF",x+254,y+92,126,27,
                AxolocatorClient.highlightsEnabled()?0xFF176B60:0xFF60404A);
        button(g,"OUTLINE: "+AxolocatorClient.outlineColorName(),x+388,y+92,152,27,0xFF24475A);

        g.fill(x+20,y+130,x+w-20,y+131,0xFF304657);
        text(g,"AXOLOTLS FOUND",x+22,y+142,0xFF83A6BE);
        text(g,"VARIANT COLOUR OUTLINES",x+w-210,y+142,0xFF83A6BE);
        List<AxolocatorClient.SearchResult> rs=AxolocatorClient.results();
        int top=y+162, visible=Math.max(0,Math.min(6,(h-213)/RH));
        if(rs.isEmpty()){
            text(g,"No axolotls detected yet.",x+26,top+25,0xFFE6F4FA);
            text(g,"Move near loaded water areas, then press RESCAN.",x+26,top+44,0xFF88A4BA);
            text(g,"Axolocator can only detect entities currently loaded by your client.",x+26,top+64,0xFF68849B);
        } else {
            for(int i=0;i<visible&&i+scroll<rs.size();i++){
                var r=rs.get(i+scroll); int ry=top+i*RH;
                boolean selected=!AxolocatorClient.selectionMode()||AxolocatorClient.isSelected(r);
                int c=r.color();
                g.fill(x+20,ry,x+w-20,ry+RH-3,selected?0xFF1C3040:0xFF172431);
                g.fill(x+27,ry+9,x+43,ry+25,c);
                text(g,selected?"✓":"○",x+48,ry+7,selected?0xFFBDFBF3:0xFF6E8799);
                text(g,r.name(),x+70,ry+6,0xFFF0F8FC);
                text(g,AxolocatorClient.distance(r),x+70,ry+21,0xFF8AA8BE);
                text(g,"X "+r.pos().getX()+"  Y "+r.pos().getY()+"  Z "+r.pos().getZ(),
                        x+w-225,ry+13,0xFFBDFBF3);
            }
        }
        int footer=y+h-57;
        g.fill(x+20,footer,x+w-20,footer+1,0xFF304657);
        String nearby=AxolocatorClient.nearbyMobSummary();
        text(g,nearby,x+22,footer+10,0xFF9AB5C9);
        text(g,rs.size()+" axolotl(s) · sorted nearest first · click a row to isolate highlights",
                x+22,footer+29,0xFF718BA3);
        super.extractRenderState(g);
    }

    @Override public boolean mouseClicked(MouseButtonEvent click,boolean doubleClick){
        if(click.button()!=0)return super.mouseClicked(click,doubleClick);
        double mx=click.x(),my=click.y();
        int w=Math.min(PW,width-24),x=px,y=py;
        if(mx>=x+w-112&&mx<=x+w-20&&my>=y+17&&my<=y+44){AxolocatorClient.rescan();scroll=0;return true;}
        if(my>=y+92&&my<=y+119){
            if(mx>=x+20&&mx<=x+112)AxolocatorClient.selectAll();
            else if(mx>=x+120&&mx<=x+246)AxolocatorClient.clearSelection();
            else if(mx>=x+254&&mx<=x+380)AxolocatorClient.toggleHighlights();
            else if(mx>=x+388&&mx<=x+540)AxolocatorClient.cycleOutlineColor();
            return true;
        }
        int top=y+162;
        if(mx>=x+20&&mx<=x+w-20&&my>=top&&my<y+Math.min(PH,height-24)-57){
            int index=scroll+(int)((my-top)/RH);
            List<AxolocatorClient.SearchResult> rs=AxolocatorClient.results();
            if(index>=0&&index<rs.size())AxolocatorClient.toggleSelection(rs.get(index));
            return true;
        }
        return super.mouseClicked(click,doubleClick);
    }
    @Override public boolean mouseScrolled(double mx,double my,double horizontal,double vertical){
        int max=Math.max(0,AxolocatorClient.results().size()-6);
        scroll=Math.max(0,Math.min(max,scroll-(int)Math.signum(vertical)*3));
        return true;
    }
}
