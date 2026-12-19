package com.standby.studio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable fun IntegratedStacks(playing: Boolean, resumed: Boolean, modifier: Modifier = Modifier, render: @Composable (String, Modifier)->Unit) {
    val context=LocalContext.current
    val store=remember { StackStore(context) }
    val ids=listOf("clock","music","lyrics","weather","photos","world")
    val defaults=remember { StandByPageConfig("widgets","Widgets",WidgetLayout.DUO,listOf(SmartStack(ids,"clock"),SmartStack(ids,"music"))) }
    val loaded=remember { store.load("widgets") }
    var page by remember { mutableStateOf(loaded.getOrNull() ?: defaults) }
    var allowRepair by remember { mutableStateOf(!loaded.isFailure) }
    var editing by remember { mutableStateOf(false) }
    var gallerySlot by remember { mutableStateOf<Int?>(null) }
    val registry=WidgetRegistry(ids.map { id -> WidgetDefinition(id,id.replaceFirstChar { it.uppercase() },when(id){"clock","world"->"Time";"music","lyrics"->"Music";"weather"->"Weather";else->"Photos"},"Existing $id widget",WidgetLayout.entries.toSet(),false) { size -> render(id,size) } })
    fun update(next: StandByPageConfig) { if(allowRepair){page=next;store.save(next)} }
    fun updateStack(index:Int,stack:SmartStack) { update(page.copy(stacks=page.stacks.mapIndexed { i,s -> if(i==index)stack else s })) }
    Column(modifier.fillMaxSize()) {
        if(!allowRepair) { Text("Saved stack could not be read. Original settings preserved."); TextButton(onClick={allowRepair=true}){Text("Allow reset to defaults")} }
        Row { TextButton(onClick={editing=!editing;gallerySlot=null}) { Text(if(editing) "Done" else "Edit stacks") }; Text(page.layout.name) }
        if(gallerySlot != null) {
            val slot=gallerySlot!!;val stack=page.stacks[slot]
            WidgetGallery(registry,page.layout,stack.widgets.toSet(),{id->updateStack(slot,page.stacks[slot].add(id))},{id->updateStack(slot,page.stacks[slot].remove(id))},{gallerySlot=null})
        } else if(editing) Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Row { WidgetLayout.entries.forEach { layout -> TextButton(onClick={val stacks=List(layout.slots){i->page.stacks.getOrNull(i) ?: SmartStack(ids,ids[i%ids.size])};update(page.copy(layout=layout,stacks=stacks))}){Text(layout.name)} } }
            page.stacks.forEachIndexed { index,stack ->
                Row { Text("Stack ${index+1}",Modifier.weight(1f));TextButton(onClick={gallerySlot=index}){Text("Gallery")} }
                Row { Text("Smart Rotate",Modifier.weight(1f));Switch(stack.autoRotate,{updateStack(index,stack.copy(autoRotate=it))}) }
                Row { listOf(30,60,120).forEach { seconds -> TextButton(onClick={updateStack(index,stack.copy(intervalSeconds=seconds))}){Text("${seconds}s")} } }
                stack.widgets.forEachIndexed { i,id -> Row { Text(id,Modifier.weight(1f));TextButton(onClick={updateStack(index,stack.copy(selected=id))}){Text(if(stack.selected==id) "Selected" else "Select")};TextButton(enabled=i>0,onClick={updateStack(index,stack.reorder(i,i-1))}){Text("Up")};TextButton(enabled=stack.widgets.size>1,onClick={updateStack(index,stack.remove(id))}){Text("Remove")} } }
                ids.filterNot{it in stack.widgets}.forEach{id->TextButton(onClick={updateStack(index,stack.add(id))}){Text("Add $id")} }
            }
        } else StandByLayout(page,Modifier.weight(1f)) { index,slot -> val stack=page.stacks[index];Column(slot){Row{TextButton(onClick={updateStack(index,stack.step(-1))}){Text("Previous")};TextButton(onClick={updateStack(index,stack.step(1))}){Text("Next")}};SmartStackSurface(stack,{updateStack(index,it)},true,resumed,stack.selected!="clock",playing,Modifier.weight(1f).fillMaxWidth()){id->render(id,Modifier.fillMaxSize())}} }
    }
}
