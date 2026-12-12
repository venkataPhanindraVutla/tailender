#!/usr/bin/env python3
"""Add Swift files (paths relative to iosApp/iosApp) to the iosApp target. Usage: xcode-add-swift.py Spike/Foo.swift ..."""
import hashlib, sys
P = "iosApp/iosApp.xcodeproj/project.pbxproj"
s = open(P).read()
for rel in sys.argv[1:]:
    if f"path = {rel};" in s or f'path = "{rel}";' in s:
        continue
    h = hashlib.md5(rel.encode()).hexdigest().upper()
    ref, bf, name = h[:24], h[8:32], rel.split("/")[-1]
    s = s.replace("/* End PBXFileReference section */",
        f'\t\t{ref} /* {name} */ = {{isa = PBXFileReference; lastKnownFileType = sourcecode.swift; path = "{rel}"; sourceTree = "<group>"; }};\n/* End PBXFileReference section */')
    s = s.replace("/* End PBXBuildFile section */",
        f"\t\t{bf} /* {name} in Sources */ = {{isa = PBXBuildFile; fileRef = {ref} /* {name} */; }};\n/* End PBXBuildFile section */")
    anchor = "2152FB032600AC8F00CF470E /* iOSApp.swift */,"
    s = s.replace("\t\t\t\t" + anchor, f"\t\t\t\t{anchor}\n\t\t\t\t{ref} /* {name} */,", 1)
    anchor = "2152FB042600AC8F00CF470E /* iOSApp.swift in Sources */,"
    s = s.replace(anchor, f"{anchor}\n\t\t\t\t{bf} /* {name} in Sources */,", 1)
open(P, "w").write(s)
