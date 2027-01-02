extends Node3D

const COPPER = "ee8947"
const INK = "18313e"
const FIELD = "ffcb47"
const NORMAL = "45d8ff"
const CURRENT = "55ffc4"

var magnet := Node3D.new()
var coil := Node3D.new()
var cue := Node3D.new()
var field := Node3D.new()
var contact: MeshInstance3D
var tip: MeshInstance3D
var scale_x := 3.2
var radius := 1.0
var ticks: Array[Label3D] = []

func solid(parent: Node3D, shape: Mesh, at: Vector3, color: String, lit := true) -> MeshInstance3D:
	var node := MeshInstance3D.new()
	var material := StandardMaterial3D.new()
	material.albedo_color = Color(color)
	if not lit:
		material.shading_mode = BaseMaterial3D.SHADING_MODE_UNSHADED
	node.material_override = material
	node.mesh = shape
	node.position = at
	parent.add_child(node)
	return node

func box(parent: Node3D, at: Vector3, size: Vector3, color: String) -> MeshInstance3D:
	var shape := BoxMesh.new()
	shape.size = size
	return solid(parent, shape, at, color)

func mark(parent: Node3D, at: Vector3, caption: String, color := "ffffff") -> Label3D:
	var label := Label3D.new()
	label.text = caption
	label.modulate = Color(color)
	label.font_size = 48
	label.pixel_size = 0.008
	label.outline_size = 5
	label.position = at
	label.billboard = BaseMaterial3D.BILLBOARD_ENABLED
	if caption in ["N","S","B","+n"]:
		label.billboard = BaseMaterial3D.BILLBOARD_DISABLED
		label.double_sided = false
		label.position.z += 0.02
	parent.add_child(label)
	return label

func rod(parent: Node3D, start: Vector3, end: Vector3, color: String, cone := false) -> MeshInstance3D:
	var shape := CylinderMesh.new()
	shape.radial_segments = 12
	shape.height = start.distance_to(end)
	shape.top_radius = 0 if cone else 0.035
	shape.bottom_radius = 0.115 if cone else 0.035
	var node := solid(parent, shape, (start + end)/2, color, false)
	node.quaternion = Quaternion(Vector3.UP, (end - start).normalized())
	return node

func arrow(parent: Node3D, start: Vector3, color: String) -> void:
	rod(parent, start, start + Vector3.RIGHT * 1.22, color)
	rod(parent, start + Vector3.RIGHT * 1.2, start + Vector3.RIGHT * 1.52, color, true)

func _ready() -> void:
	var sun := DirectionalLight3D.new()
	add_child(sun)
	sun.rotation_degrees = Vector3(-48, -28, 0)
	sun.shadow_enabled = true
	var env := WorldEnvironment.new()
	env.environment = Environment.new()
	env.environment.ambient_light_source = Environment.AMBIENT_SOURCE_COLOR
	env.environment.ambient_light_color = Color.WHITE
	env.environment.ambient_light_energy = 0.32
	add_child(env)
	box(self, Vector3(0,-1.72,0), Vector3(9.4,0.3,4.3), "855534")
	box(self, Vector3(0,-1.9,0), Vector3(9.25,0.1,4.1), INK)
	for x in [-4,4]:
		for z in [-1.6,1.6]:
			box(self, Vector3(x,-2.35,z), Vector3(0.32,0.9,0.32), INK)
	box(self, Vector3(0,-1.48,0), Vector3(8.4,0.18,0.82), INK)
	box(self, Vector3(0,-1.5,0.88), Vector3(8.4,0.13,0.73), "bbac91")
	for i in range(-20,21):
		var major := i % 5 == 0
		box(self, Vector3(i*0.2,-1.426,0.69), Vector3(0.022,0.015,0.32 if major else 0.14), INK)
	for i in [-1,0,1]:
		var tick := mark(self, Vector3(i*3.2,-1.35,1.04), str(i), INK)
		ticks.append(tick)
		tick.pixel_size = 0.005
	add_child(magnet)
	for sign_x in [-1,1]:
		box(magnet, Vector3(sign_x*0.39,0,0), Vector3(0.78,0.51,0.51), "287bb9" if sign_x < 0 else "cd4537")
		mark(magnet, Vector3(sign_x*0.4,0,0.28), "S" if sign_x < 0 else "N")
	add_child(field)
	arrow(field, Vector3(-2.7,1.05,-0.42), FIELD)
	mark(field, Vector3(-2.1,1.34,-0.42), "B", FIELD)
	add_child(coil)
	arrow(coil, Vector3(0.3,0.43,0), NORMAL)
	mark(coil, Vector3(2,0.43,0), "+n", NORMAL)
	coil.add_child(cue)
	for i in range(15):
		rod(cue, arc(i), arc(i+1), CURRENT)
	tip = rod(cue, arc(15), arc(17), CURRENT, true)
	for z in [-0.78,0.78]:
		rod(self, Vector3(0,0,z), Vector3(0,-1.54,z), INK)
		rod(self, Vector3(0,-1.54,z), Vector3(2.5,-1.54,z), INK)
		rod(self, Vector3(2.5,-1.54,z), Vector3(2.5,-1.54,z*0.48), INK)
	contact = box(self, Vector3(2.5,-1.48,-0.38), Vector3(0.11,0.11,0.8), FIELD)


# +Y toward +Z is counterclockwise as seen from +X.
func arc(i: int) -> Vector3:
	var a := i*0.17
	return Vector3(0.36,1.24*cos(a),1.24*sin(a))

func update_scene(s: PackedStringArray) -> void:
	scale_x = 3.2/s[12].to_float()
	for i in 3:
		ticks[i].text = str((i-1)*s[12].to_float())
	magnet.position.x = scale_x*s[4].to_float()
	coil.rotation.z = deg_to_rad(s[5].to_float())
	contact.rotation.x = 0 if s[6]=="1" else -0.85
	contact.position = Vector3(2.5,-1.48,-0.38) + contact.basis.z*0.4
	field.visible = s[16].to_float()>0
	var sense := s[10].to_int()
	cue.visible = sense != 0
	tip.position = (arc(15)+arc(17))/2 if sense>0 else (arc(0)+arc(-2))/2
	tip.quaternion = Quaternion(Vector3.UP, (arc(17)-arc(15) if sense>0 else arc(-2)-arc(0)).normalized())
	var turns := mini(9,s[15].to_int())
	var r := 0.6 + 0.55*sqrt(s[14].to_float()/0.05)
	if coil.get_child_count() == 4 + turns and is_equal_approx(radius,r):
		return
	radius = r
	while coil.get_child_count()>4:
		var old := coil.get_child(-1)
		coil.remove_child(old)
		old.queue_free()
	for i in turns:
		var ring := TorusMesh.new()
		ring.rings = 48
		ring.ring_segments = 10
		ring.inner_radius = r-0.034
		ring.outer_radius = r+0.034
		var turn := solid(coil, ring, Vector3((i-(turns-1)/2.0)*0.087,0,0), COPPER)
		turn.rotation.z = PI/2
