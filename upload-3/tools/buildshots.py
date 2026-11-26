import sys, math
from realmrender import *
W, H = int(sys.argv[2]), int(sys.argv[3]); i = int(sys.argv[1])
names = ["cabin", "shrine", "graveyard", "well", "tree", "chapel", "watchtower", "burned_house", "pit", "effigy"]
cx, cz = 20 + i * 37 + 0.5, 38.5
dist = [24, 22, 26, 11, 15, 30, 40, 24, 22, 28][i]; up = [11, 12, 14, 7, 7, 15, 12, 12, 16, 9][i]
tgt_y = 60 + [2, 1, 1, 1, 3, 6, 11, 2, -2, 10][i]
ang = math.radians(-35)
cam = (cx + math.sin(ang) * -dist, 60 + up, cz - math.cos(ang) * dist)
yaw = math.degrees(math.atan2(cx - cam[0], cz - cam[2]))
pitch = -math.degrees(math.atan2(cam[1] - tgt_y, math.hypot(cx - cam[0], cz - cam[2])))
shot("builds", cam, yaw, pitch, 0.42, (40, 160), (0.16, 0.17, 0.2), (0.1, 0.12, 0.12), [], W, H, f"/home/claude/build_{names[i]}.png")
print("ok", names[i])
