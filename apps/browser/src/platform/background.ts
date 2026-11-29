import { ConsoleLogService } from "@bitwarden/common/platform/services/console-log.service";

import MainBackground from "../background/main.background";

import { installM3bDeviceKey } from "./m3b-device-key";

const logService = new ConsoleLogService(false);
installM3bDeviceKey().catch((error) => logService.error(error));
const bitwardenMain = ((self as any).bitwardenMain = new MainBackground());
bitwardenMain.bootstrap().catch((error) => logService.error(error));
