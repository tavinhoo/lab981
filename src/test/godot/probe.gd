var start := 0
var mode := ""
var samples: Array[int] = []
var previous := 0
var folder := OS.get_executable_path().get_base_dir()+"/"
var report := FileAccess.open(folder+str(OS.get_process_id())+"-data.txt",FileAccess.WRITE)
var seen := ""

func measure() -> void:
	var now := Time.get_ticks_msec()
	if sequence=="":
		return
	if start==0:
		start = now
		report.store_line(RenderingServer.get_video_adapter_name())
	var elapsed := now-start
	if not editable and mode=="":
		return
	if sequence!=seen:
		report.store_line(str(elapsed)+" "+readings.text+" "+values.text+" "+hint.text)
		report.flush()
		seen = sequence
	if mode=="":
		mode = "init"
		edit("position",1.2)
	elif elapsed>350 and mode=="init":
		report.store_line(hint.text)
		edit("angle",90)
		mode = "angle"
	elif elapsed>580 and mode=="angle":
		get_viewport().get_texture().get_image().save_png(folder+"across.png")
		edit("angle",0)
		mode = "reset"
	elif elapsed>770 and mode=="reset":
		mode = "orbit"
		previous = now
	elif mode=="orbit":
		orient(yaw+0.014,pitch)
		samples.append(now-previous)
		previous = now
		if elapsed>1450:
			report.store_line("orbit "+str(samples))
			samples.clear()
			mode = "play"
			previous = 0
			home()
	elif mode=="play" and not editable:
		if previous>0:
			samples.append(now-previous)
		previous = now
		if samples.size()>=55:
			report.store_line("play "+str(samples))
			mode = "seek"
	elif mode=="seek" and readings.text.begins_with("t = 3 s"):
		mode = "capture"
	elif mode=="capture":
		get_viewport().get_texture().get_image().save_png(folder+"bench.png")
		along()
		mode = "axis"
	elif mode=="axis":
		get_viewport().get_texture().get_image().save_png(folder+"normal.png")
		mode = "done"
	report.flush()
