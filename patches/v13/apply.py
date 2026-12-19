from pathlib import Path
import sys,zipfile,tempfile,shutil
source=Path(sys.argv[1]).resolve();here=Path(__file__).parent
with tempfile.TemporaryDirectory() as d:
 root=Path(d)
 with zipfile.ZipFile(source) as z:
  for n in z.namelist():
   if not (root/n).resolve().is_relative_to(root):raise ValueError('Unsafe archive')
  z.extractall(root)
 project=root/'StandByAndroid';src=project/'app/src/main/java/com/standby/studio';p=src/'MainActivity.kt';s=p.read_text()
 start=s.index('                    0 -> Row(');end=s.index('                    1 -> MusicStudio',start)
 old=s[start:end]
 s=s[:start]+'''                    0 -> if(useStacks) IntegratedStacks(song.playing, lifecycleResumed, Modifier.fillMaxSize()) { id, slot ->
                        when(id) {
                            "clock" -> CardBlock(slot) { Text(clock,color=White,fontSize=48.sp,fontWeight=FontWeight.Bold) }
                            "music" -> CardBlock(slot) { Text(song.title,color=White,maxLines=2);Text(song.artist,color=Muted); IconButton(onClick=MusicBridge::toggle){Icon(if(song.playing) Icons.Default.Pause else Icons.Default.PlayArrow,"Play or pause",tint=White)};TextButton(onClick={page=1}){Text("Full player")} }
                            "lyrics" -> SyncedLyrics(lyrics,currentPosition,modifier=slot)
                            "weather" -> WeatherWidget(slot)
                            "photos" -> PhotoWidget(slot)
                            "world" -> WorldClockWidget(slot)
                        }
                    } else '''+old.strip().removeprefix('0 -> ')+ '\n'+s[end:]
 anchor='    var settingsOpen by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }'
 assert anchor in s
 s=s.replace(anchor,anchor+'''
    val stackPrefs=remember { context.getSharedPreferences("standby_stack_ui",0) }
    var useStacks by remember { mutableStateOf(stackPrefs.getBoolean("enabled",true)) }
    val owner=androidx.lifecycle.compose.LocalLifecycleOwner.current
    val lifecycleState by owner.lifecycle.currentStateFlow.collectAsState()
    val lifecycleResumed=lifecycleState.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED)''')
 s=s.replace('Text("Settings",color=White,fontSize=24.sp)','Text("Settings",color=White,fontSize=24.sp)\n                    Row { Text("Smart Stack",Modifier.weight(1f),color=White);Switch(useStacks,{useStacks=it;stackPrefs.edit().putBoolean("enabled",it).apply()}) }')
 p.write_text(s);shutil.copyfile(here/'IntegratedStacks.kt',src/'IntegratedStacks.kt')
 gradle=project/'app/build.gradle.kts';g=gradle.read_text().replace('dependencies {','dependencies {\n    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")');gradle.write_text(g)
 out=source.with_name('StandByAndroid_V13_Gallery.zip')
 with zipfile.ZipFile(out,'w',zipfile.ZIP_DEFLATED) as z:
  for f in project.rglob('*'):
   if f.is_file():z.write(f,f.relative_to(root))
 print(out)
