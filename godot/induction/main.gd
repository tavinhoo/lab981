extends Node3D

const Bench = preload("res://apparatus.gd")
var bench := Bench.new()
var camera := Camera3D.new()
var peer := StreamPeerTCP.new()
var pending := PackedByteArray()
var connected := false
var words := {}
var sequence := ""
var last_hint := ""
var notice_until := 0
var editable := false
var orbit := false
var drag := false
var offset := 0.0
var yaw := 0.0
var pitch := 0.0
var distance := 0.0
var readings: Label
var values: Label
var sense: Label
var hint: Label
var angle := SpinBox.new()
var buttons: Array[Button] = []

func _ready() -> void:
	var args := OS.get_cmdline_user_args()
	if args.size()!=1 or not OS.has_environment("LAB981_VIEW_TOKEN"):
		get_tree().quit(1)
		return
	add_child(bench)
	add_child(camera)
	camera.fov = 40
	home()
	if peer.connect_to_host("127.0.0.1", args[0].to_int()) != OK:
		get_tree().quit(1)

func send(line: String) -> void:
	if peer.put_data((line+"\n").to_utf8_buffer()) != OK:
		get_tree().quit(1)

func _process(_delta: float) -> void:
	peer.poll()
	if peer.get_status()==StreamPeerTCP.STATUS_CONNECTING:
		return
	if peer.get_status()!=StreamPeerTCP.STATUS_CONNECTED:
		get_tree().quit()
		return
	if not connected:
		connected = true
		peer.set_no_delay(true)
		send("HELLO\t1\t"+OS.get_environment("LAB981_VIEW_TOKEN"))
	var count := peer.get_available_bytes()
	if count>16384:
		get_tree().quit(1)
		return
	if count:
		pending.append_array(peer.get_data(count)[1])
		if pending.size()>16384:
			get_tree().quit(1)
			return
		var end := pending.find(10)
		while end>=0:
			receive(pending.slice(0,end).get_string_from_utf8().split("\t"))
			pending = pending.slice(end+1)
			end = pending.find(10)

func receive(s: PackedStringArray) -> void:
	if s.size()<3 or s[1]!="1":
		get_tree().quit(1)
		return
	if s[0]=="L" and words.is_empty():
		for i in range(2,s.size()):
			var pair := s[i].split("=",true,1)
			words[pair[0]] = pair[1]
		build_ui()
	elif s[0]=="S" and s.size()==21 and not words.is_empty():
		sequence = s[2]
		editable = s[11]=="1"
		bench.update_scene(s)
		readings.text = s[18]
		values.text = s[19]
		sense.text = (words.closed if s[6]=="1" else words.openLoop)+"   ·   "+s[20]
		if not drag and (sequence!=last_hint or Time.get_ticks_msec()>notice_until):
			hint.text = words.drag if editable else words.locked
			last_hint = sequence
		if s[17]!="-":
			hint.text = words[s[17]]
			notice_until = Time.get_ticks_msec()+1800
		angle.editable = editable
		if not editable or not angle.get_line_edit().has_focus() or s[17]!="-":
			angle.set_value_no_signal(s[5].to_float())
		for b in buttons:
			b.disabled = not editable
		send("A\t1\t"+sequence)
	else:
		get_tree().quit(1)

func row(layer: CanvasLayer, y: int) -> HBoxContainer:
	var line := HBoxContainer.new()
	layer.add_child(line)
	line.anchor_right = 1.0
	line.alignment = BoxContainer.ALIGNMENT_CENTER
	line.grow_horizontal = Control.GROW_DIRECTION_BOTH
	line.offset_top = y
	line.add_theme_constant_override("separation",16)
	return line

func caption(line: HBoxContainer, title: String, color := "f5eedc", size := 16) -> Label:
	var label := Label.new()
	line.add_child(label)
	label.text = title
	label.add_theme_color_override("font_color",Color(color))
	label.add_theme_font_size_override("font_size",size)
	label.add_theme_color_override("font_outline_color",Color("0a202b"))
	label.add_theme_constant_override("outline_size",5)
	return label

func action(line: HBoxContainer, title: String, callback: Callable) -> Button:
	var button := Button.new()
	line.add_child(button)
	button.text = title
	button.pressed.connect(callback)
	return button

func build_ui() -> void:
	get_window().title = words.title
	get_window().min_size = Vector2i(820,550)
	var layer := CanvasLayer.new()
	add_child(layer)
	for y in [0,465]:
		var backdrop := ColorRect.new()
		layer.add_child(backdrop)
		backdrop.color = Color("081a25ee")
		backdrop.position.y = y
		backdrop.size = Vector2(900,110 if y==0 else 135)
		backdrop.mouse_filter = Control.MOUSE_FILTER_IGNORE
	readings = caption(row(layer,14),"","ffffff",19)
	values = caption(row(layer,45),"","ffffff",19)
	var legend := row(layer,80)
	caption(legend,words.field,Bench.FIELD)
	caption(legend,words.normal,Bench.NORMAL)
	caption(legend,words.cue,Bench.CURRENT)
	sense = caption(row(layer,470),"",Bench.CURRENT)
	hint = caption(row(layer,501),"")
	var bar := row(layer,544)
	action(bar,words.home,home)
	action(bar,words.front,orient.bind(0.0,0.12))
	action(bar,words.axis,along)
	caption(bar,words.angle)
	bar.add_child(angle)
	angle.max_value = 180
	angle.step = 0.1
	angle.select_all_on_focus = true
	angle.suffix = "°"
	angle.custom_minimum_size.x = 110
	angle.value_changed.connect(func(value): edit("angle",value))
	for degrees in [0,90]:
		buttons.append(action(bar,str(degrees)+"°",edit.bind("angle",degrees)))

func edit(key: String, value: float) -> void:
	if editable:
		send("E\t1\t"+sequence+"\t"+key+"\t"+str(value))

func home() -> void:
	distance = 10.5
	orient(0.52,0.36)

func orient(horizontal: float, vertical: float) -> void:
	yaw = horizontal
	pitch = vertical
	var target := Vector3(0,-0.25,0)
	camera.position = target+distance*Vector3(sin(yaw)*cos(pitch),sin(pitch),cos(yaw)*cos(pitch))
	camera.look_at(target,Vector3(-sin(yaw)*sin(pitch),cos(pitch),-cos(yaw)*sin(pitch)))

func along() -> void:
	orient(PI/2,bench.coil.rotation.z)

func track(mouse: Vector2) -> Variant:
	var hit = Plane(Vector3.UP,0).intersects_ray(camera.project_ray_origin(mouse),camera.project_ray_normal(mouse))
	return null if hit==null else hit.x/bench.scale_x

func _unhandled_input(event: InputEvent) -> void:
	if event is InputEventMouseButton:
		if event.button_index==MOUSE_BUTTON_LEFT:
			if event.pressed:
				var x = track(event.position)
				var center := camera.unproject_position(bench.magnet.position)
				drag = editable and x!=null and abs(sin(pitch))>0.08 and center.distance_to(event.position)<440/distance
				if drag:
					offset = bench.magnet.position.x/bench.scale_x-x
				orbit = not drag
			else:
				var x = track(event.position)
				if drag and x!=null and editable:
					edit("position",snappedf(x+offset,0.001))
				drag = false
				orbit = false
		elif event.pressed and event.button_index in [MOUSE_BUTTON_WHEEL_UP,MOUSE_BUTTON_WHEEL_DOWN]:
			distance = clampf(distance*(0.9 if event.button_index==MOUSE_BUTTON_WHEEL_UP else 1.11),4,18)
			orient(yaw,pitch)
	elif event is InputEventMouseMotion and drag:
		var x = track(event.position)
		if x!=null:
			hint.text = "x₀ → "+str(snappedf(x+offset,0.001))+" m"
	elif event is InputEventMouseMotion and orbit:
		orient(yaw-event.relative.x*0.008,clampf(pitch+event.relative.y*0.008,-1.45,1.45))
