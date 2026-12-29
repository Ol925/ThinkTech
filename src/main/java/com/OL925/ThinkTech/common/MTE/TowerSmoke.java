package com.OL925.ThinkTech.common.MTE;
import java.io.*;
import java.util.*;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.fluids.FluidStack;
import gregtech.common.GTDummyWorld;
import gregtech.api.GregTechAPI;
import gregtech.api.enums.*;
import gregtech.api.logic.ProcessingLogic;
import gregtech.api.recipe.*;
import gregtech.api.util.*;
import gregtech.api.metatileentity.BaseMetaTileEntity;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.structure.error.StructureError;
import com.OL925.ThinkTech.common.init.*;
import com.OL925.ThinkTech.common.block.*;
import static com.OL925.ThinkTech.common.Material.ThTMaterial.*;
import com.OL925.ThinkTech.Recipe.ThTRecipeMap;
import bartworks.system.material.Werkstoff;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
@Mod(modid="towersmoke",version="1",dependencies="after:gregtech")
public class TowerSmoke {
 static PrintWriter log;
 static void ok(boolean b,Object detail){if(!b)throw new AssertionError(detail);}
 static class W extends GTDummyWorld {
  Map<Integer,Block> blocks=new HashMap<>();Map<Integer,Integer> metas=new HashMap<>();Map<Integer,TileEntity> tiles=new HashMap<>();
  int key(int x,int y,int z){return y*4096+(x+24)*64+z+24;}
  public boolean blockExists(int x,int y,int z){return true;}
  public Block getBlock(int x,int y,int z){return blocks.getOrDefault(key(x,y,z),Blocks.air);}
  public int getBlockMetadata(int x,int y,int z){return metas.getOrDefault(key(x,y,z),0);}
  public TileEntity getTileEntity(int x,int y,int z){return tiles.get(key(x,y,z));}
  public boolean setBlock(int x,int y,int z,Block b,int meta,int flags){int k=key(x,y,z);blocks.put(k,b);metas.put(k,meta);tiles.remove(k);return true;}
  public void markTileEntityChunkModified(int x,int y,int z,TileEntity t){}
  public void markBlockForUpdate(int x,int y,int z){}
  IMetaTileEntity add(int x,int y,int z,ItemStack s){int id=s.getItemDamage();BaseMetaTileEntity t=new BaseMetaTileEntity();t.setWorldObj(this);t.xCoord=x;t.yCoord=y;t.zCoord=z;t.setMetaTileID((short)id);IMetaTileEntity machine=GregTechAPI.METATILEENTITIES[id].newMetaEntity(t);machine.setBaseMetaTileEntity(t);setBlock(x,y,z,GregTechAPI.sBlockMachines,machine.getTileEntityBaseType(),3);tiles.put(key(x,y,z),t);return machine;}
 }
 static ThT_FixedBedAdsorptionTower make(W w){return (ThT_FixedBedAdsorptionTower)w.add(0,70,0,ThTList.FixedBedAdsorptionTower.get(1));}
 static boolean check(ThT_FixedBedAdsorptionTower t){t.clearHatches();List<StructureError> errors=new ArrayList<>();t.checkMachine(t.getBaseMetaTileEntity(),null,errors);if(!errors.isEmpty())log.println("struct: "+errors.get(0));return errors.isEmpty();}
 static void structure(int n,int tier,boolean exotic){
 W w=new W();ThT_FixedBedAdsorptionTower t=make(w);ItemStack st=ThTList.FixedBedAdsorptionTower.get(n);com.gtnewhorizon.structurelib.alignment.constructable.ChannelDataAccessor.setChannelData(st,"distributor",tier);t.construct(st,false);
 int count=0,last=0,grates=0;for(int k:w.blocks.keySet()){if(w.blocks.get(k)==ThTBlockLoader.liquidDistributor){last=k;count++;ok(w.metas.get(k)==tier-1,"channel");}if(w.blocks.get(k)==gregtech.api.casing.Casings.GrateMachineCasing.getBlock()&&w.metas.get(k)==gregtech.api.casing.Casings.GrateMachineCasing.meta)grates++;}
 log.println(n+" beds, blocks="+w.blocks.size()+" distributors="+count+" grates="+grates);ok(count==12*n&&grates==24*n&&w.blocks.size()==158+108*n,"piece counts");
 ItemList[] items={ItemList.Hatch_Input_HV,ItemList.Hatch_Input_HV,ItemList.Hatch_Output_HV,ItemList.Hatch_Output_HV,ItemList.Hatch_Input_Bus_HV,ItemList.Hatch_Maintenance,ItemList.Hatch_Energy_HV};
 for(int x=-3;x<=3;x++)w.add(x,69,0,items[x+3].get(1));
 if(exotic)w.add(3,69,0,tectech.thing.CustomItemList.eM_energyMulti4_EV.get(1));
 ok(check(t)&&t.bedCount==n&&t.distributorTier.meta==tier-1,"valid tower");
 if(!exotic){
  t.mInputBusses.get(0).getRealInventory()[0]=caesiumSorbent.get(OrePrefixes.dust,1);
  t.mInputHatches.get(0).mFluid=rareAlkaliMetalConcentrate.getFluidOrGas(4000);t.mInputHatches.get(1).mFluid=Materials.HydrochloricAcid.getFluid(1000);
  ok(t.checkProcessing().wasSuccessful()&&t.lEUt==-480&&t.mMaxProgresstime==240,"hatch process "+t.lEUt);log.println("ordinary hatch cycle PASS");
 }
 w.metas.put(last,tier%4);ok(!check(t),"mixed accepted");w.metas.put(last,tier-1);
 w.setBlock(3,69,0,ThTBlockLoader.thtCasings0,ThTCasings0.CHEMICAL_CASING,3);ok(!check(t),"no power");
 }
 static ProcessingLogic run(ThT_FixedBedAdsorptionTower t,int power,int p,boolean rb,boolean lock){
  ItemStack sorb=(rb?rubidiumSorbent:caesiumSorbent).get(OrePrefixes.dust,1);
  FluidStack solution=(rb?rubidiumMotherLiquor:rareAlkaliMetalConcentrate).getFluidOrGas(4000*p);
  ProcessingLogic logic=t.createProcessingLogic().setMachine(t).setRecipeMap(t.getRecipeMap()).setRecipeLocking(t,lock).setAvailableVoltage(power).setAvailableAmperage(1).setAmperageOC(true).setInputItems(sorb).setInputFluids(solution,Materials.HydrochloricAcid.getFluid((rb?4000:1000)*p));
  ok(logic.process().wasSuccessful(),"process "+p);ok(sorb.stackSize==1,"catalyst");
  int par=logic.getCurrentParallels();ok(solution.amount==4000*(p-par),"consumed");
  ok(logic.getOutputFluids()[0].isFluidStackIdentical((rb?enrichedRubidiumSolution:enrichedCaesiumSolution).getFluidOrGas(par*(rb?4000:1000))),"product");
  if(!rb)ok(logic.getOutputFluids()[1].isFluidStackIdentical(rubidiumMotherLiquor.getFluidOrGas(4000*par)),"mother");return logic;
 }
 static void limits(){
  for(int n:new int[]{0,9}){
   W w=new W();ThT_FixedBedAdsorptionTower t=make(w);ItemStack s=ThTList.FixedBedAdsorptionTower.get(1);
   t.getStructureDefinition().build(t,s,"bottom",w,t.getExtendedFacing(),0,70,0,3,1,0);
   for(int i=0;i<n;i++)t.getStructureDefinition().build(t,s,"bed",w,t.getExtendedFacing(),0,70,0,3,5+4*i,0);
   t.getStructureDefinition().build(t,s,"top",w,t.getExtendedFacing(),0,70,0,3,4+4*n,0);
   t.clearHatches(); List<StructureError> errors=new ArrayList<>();t.checkMachine(t.getBaseMetaTileEntity(),null,errors);
   ok(errors.contains(n==0?gregtech.api.structure.error.StructureErrorRegistry.TOO_SHORT_HEIGHT:gregtech.api.structure.error.StructureErrorRegistry.TOO_TALL),"beds "+n+errors);
  }
  W w=new W();ThT_FixedBedAdsorptionTower t=make(w);t.construct(ThTList.FixedBedAdsorptionTower.get(2),false);
  ItemList[] items={ItemList.Hatch_Input_HV,ItemList.Hatch_Input_HV,ItemList.Hatch_Output_HV,ItemList.Hatch_Output_HV,ItemList.Hatch_Input_Bus_HV,ItemList.Hatch_Maintenance,ItemList.Hatch_Energy_HV};
  for(int x=-3;x<=3;x++)w.add(x,69,0,items[x+3].get(1));
  int step=w.getBlock(0,69,1)==Blocks.air?-1:1;
  w.add(0,80,step,ItemList.Hatch_Maintenance.get(1));ok(!check(t),"extra maintenance");
  w.add(0,80,step,ItemList.Hatch_Output_Bus_HV.get(1));ok(check(t),"cap bus");
  int c=8;
  for(int y=69;y<=70;y++)for(int x=-3;x<=3;x++)for(int z=1;z<=6;z++)if(Math.abs(x)==3||z==6){w.add(x,y,z*step,ItemList.Hatch_Output_Bus_HV.get(1));c++;if(c==34)ok(check(t),"110");if(c==35){ok(!check(t),"109");log.println("height, maintenance, casing budget PASS");return;}}
 }
 static void logic(){
  ThT_FixedBedAdsorptionTower t=make(new W());log.println(t.getBaseMetaTileEntity().getMetaTileID()+" "+String.join(" ",t.createTooltip().getInformation()));
  for(int n=1;n<=8;n++)for(int i=0;i<4;i++){
   t.bedCount=n;t.distributorTier=LiquidDistributorTier.fromMeta(i);int cap=128*n*(1<<i),e=480-24*(n-1);ok(t.getMaxParallelRecipes()==cap,"cap");
   for(boolean rb:new boolean[]{false,true}){
    ProcessingLogic l=run(t,512,1,rb,false);ok(l.getDuration()==new int[]{240,160,120,80}[i]&&l.getCalculatedEut()==e,n+" "+i+" "+l.getDuration()+" "+l.getCalculatedEut());
   }
  }log.println("64 cases PASS");
  ProcessingLogic l=run(t,8192*312,8192,false,false);ok(l.getCurrentParallels()==8192&&l.getCalculatedEut()==2555904&&l.getDuration()==80,"full "+l.getCurrentParallels()+" "+l.getCalculatedEut());
  t.setAlwaysMaxParallel(false);t.setPowerPanelMaxParallel(3);l=run(t,1024,5,true,false);ok(l.getCurrentParallels()==3,"panel");
  t.setPowerPanelMaxParallel(1);
  ProcessingLogic bat=t.createProcessingLogic().setMachine(t).setRecipeMap(t.getRecipeMap()).setAvailableVoltage(2048).setAvailableAmperage(1).setBatchSize(4).setInputItems(caesiumSorbent.get(OrePrefixes.dust,1)).setInputFluids(rareAlkaliMetalConcentrate.getFluidOrGas(16000),Materials.HydrochloricAcid.getFluid(4000));
  ok(bat.process().wasSuccessful()&&bat.getCurrentParallels()==4&&bat.getDuration()==80,"batch "+bat.getCurrentParallels()+" "+bat.getDuration());
  ProcessingLogic blocked=t.createProcessingLogic().setMachine(t).setRecipeMap(t.getRecipeMap()).setAvailableVoltage(512).setAvailableAmperage(1).setVoidProtection(true,true).setInputItems(caesiumSorbent.get(OrePrefixes.dust,1)).setInputFluids(rareAlkaliMetalConcentrate.getFluidOrGas(4000),Materials.HydrochloricAcid.getFluid(1000));
  ok(!blocked.process().wasSuccessful(),"blocked outputs");log.println("batch and protection PASS");
  t.setPowerPanelMaxParallel(1);t.bedCount=1;t.distributorTier=LiquidDistributorTier.fromMeta(0);l=run(t,2048,1,false,true);ok(l.getDuration()==60&&l.getCalculatedEut()==1920,"perfect OC");
  l.clear();l.setInputItems(rubidiumSorbent.get(OrePrefixes.dust,1)).setInputFluids(rareAlkaliMetalConcentrate.getFluidOrGas(4000),Materials.HydrochloricAcid.getFluid(1000));ok(!l.process().wasSuccessful(),"locked wrong catalyst");
  ok(ThTRecipeMap.FixedBedAdsorptionTower.findRecipeQuery().voltage(512).items().fluids(rareAlkaliMetalConcentrate.getFluidOrGas(4000),Materials.HydrochloricAcid.getFluid(1000)).find()==null,"missing sorbent");log.println("full, panel, OC, catalyst lock PASS");
 }
 static void chain(boolean rb){
  Werkstoff sorb=rb?rubidiumSorbent:caesiumSorbent,chloride=rb?rubidiumChloride:caesiumChloride;
  GTRecipe mix=RecipeMaps.mixerRecipes.findRecipeQuery().voltage(512).items(Materials.Zeolite.getDust(4),Materials.Carbon.getDust(2),(rb?Materials.Nickel:Materials.Iron).getDust(2)).fluids(GTModHandler.getDistilledWater(1000)).find();ok(mix!=null&&mix.getOutput(0).isItemEqual(sorb.get(OrePrefixes.dust)),"mixer");
  GTRecipe ev=ThTRecipeMap.MultiEffectEvaporator.findRecipeQuery().voltage(0).items().fluids((rb?enrichedRubidiumSolution:enrichedCaesiumSolution).getFluidOrGas(1000)).find();ok(ev!=null&&ev.getOutput(0).isItemEqual(chloride.get(OrePrefixes.dust))&&ev.getOutput(0).stackSize==2,"evap");
  boolean found=false;for(GTRecipe r:RecipeMaps.electrolyzerRecipes.getAllRecipes())for(ItemStack in:r.mInputs)if(in!=null&&in.isItemEqual(ev.getOutput(0))){log.println(mix.getOutput(0).getDisplayName()+" -> "+ev.getOutput(0).getDisplayName()+" -> "+Arrays.toString(r.mOutputs));found=in.stackSize==2&&r.getOutput(0).isItemEqual((rb?Materials.Rubidium:Materials.Caesium).getDust(1));}ok(found,"electrolysis");
 }
 @Mod.EventHandler public void test(FMLLoadCompleteEvent event)throws Exception{
 try(PrintWriter w=new PrintWriter("tower-check.txt","UTF-8")){log=w;
 try{limits();}catch(Throwable t){t.printStackTrace(w);}
 for(Runnable task:new Runnable[]{()->{ok(RecipeMaps.assemblerRecipes.getAllRecipes().stream().anyMatch(r->r.mOutputs.length>0&&r.mOutputs[0]!=null&&r.mOutputs[0].isItemEqual(ThTList.FixedBedAdsorptionTower.get(1))&&r.mEUt==480),"controller");chain(false);chain(true);},TowerSmoke::logic,()->structure(1,1,false),()->structure(8,4,true)})try{task.run();w.println("PASS");}catch(Throwable t){t.printStackTrace(w);}}
 net.minecraft.client.Minecraft.getMinecraft().shutdown();}
}
