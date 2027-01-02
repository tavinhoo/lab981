extends SceneTree

func _initialize() -> void:
	var file := FileAccess.open(OS.get_cmdline_user_args()[0], FileAccess.WRITE)
	file.store_line(Engine.get_license_text())
	for component in Engine.get_copyright_info():
		file.store_line(component.name)
		for part in component.parts:
			file.store_line("\n".join(part.copyright))
			file.store_line(part.license)
	for license_name in Engine.get_license_info():
		file.store_line(license_name)
		file.store_line(Engine.get_license_info()[license_name])
	file.close()
	quit()
