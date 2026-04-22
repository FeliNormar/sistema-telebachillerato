using System;
using System.Diagnostics;
using System.IO;
using System.Net;
using System.Threading;
using System.Windows.Forms;

class TebaLauncher {

    static string AppDir;
    static string JavaW;
    static string Jar;
    static string Data;
    static string Log;
    static readonly string Url = "http://localhost:8080";

    [STAThread]
    static void Main() {
        try {
            // Ruta absoluta del .exe — funciona desde acceso directo o doble clic
            AppDir = Path.GetDirectoryName(
                        new Uri(System.Reflection.Assembly.GetExecutingAssembly().CodeBase).LocalPath);
            JavaW  = Path.Combine(AppDir, "runtime", "bin", "javaw.exe");
            Jar    = Path.Combine(AppDir, "app", "sistema-inscripciones-1.0.0.jar");
            Data   = Path.Combine(AppDir, "data");
            Log    = Path.Combine(AppDir, "teba.log");

            Directory.CreateDirectory(Data);

            if (!EstaCorreindo()) {
                IniciarServidor();
                if (!EsperarServidor(45)) {
                    string detalle = File.Exists(Log)
                        ? "\n\n" + LeerUltimasLineas(Log, 8)
                        : "\nNo se genero archivo de log.";
                    MessageBox.Show(
                        "El sistema no pudo iniciar en 45 segundos." + detalle,
                        "TEBA - Error", MessageBoxButtons.OK, MessageBoxIcon.Error);
                    return;
                }
            }

            AbrirVentana();

        } catch (Exception ex) {
            MessageBox.Show(
                "Error al iniciar:\n" + ex.Message,
                "TEBA - Error", MessageBoxButtons.OK, MessageBoxIcon.Error);
        }
    }

    static bool EstaCorreindo() {
        try {
            HttpWebRequest req = (HttpWebRequest)WebRequest.Create(Url);
            req.Timeout = 1500;
            req.AllowAutoRedirect = false;
            HttpWebResponse resp = (HttpWebResponse)req.GetResponse();
            resp.Close();
            return true;
        } catch (WebException ex) {
            if (ex.Response != null) { ex.Response.Close(); return true; }
            return false;
        } catch {
            return false;
        }
    }

    static void IniciarServidor() {
        string java = File.Exists(JavaW) ? JavaW : "javaw";
        string dataFwd = Data.Replace('\\', '/');
        string appFwd  = AppDir.Replace('\\', '/');

        // Construir argumentos — rutas entre comillas para manejar espacios
        string args = string.Format(
            "-jar \"{0}\" " +
            "--spring.datasource.url=\"jdbc:h2:file:{1}/teba_db\" " +
            "--server.port=8080 " +
            "--teba.pdf.output-dir=\"{2}/inscripciones\"",
            Jar, dataFwd, appFwd);

        ProcessStartInfo psi = new ProcessStartInfo();
        psi.FileName         = java;
        psi.Arguments        = args;
        psi.WorkingDirectory = AppDir;
        psi.CreateNoWindow   = true;
        psi.UseShellExecute  = false;
        psi.RedirectStandardOutput = true;
        psi.RedirectStandardError  = true;

        Process proc = new Process();
        proc.StartInfo = psi;
        proc.OutputDataReceived += delegate(object s, DataReceivedEventArgs e) {
            if (e.Data != null) try { File.AppendAllText(Log, e.Data + "\n"); } catch {}
        };
        proc.ErrorDataReceived += delegate(object s, DataReceivedEventArgs e) {
            if (e.Data != null) try { File.AppendAllText(Log, e.Data + "\n"); } catch {}
        };
        proc.Start();
        proc.BeginOutputReadLine();
        proc.BeginErrorReadLine();
    }

    static bool EsperarServidor(int segundos) {
        for (int i = 0; i < segundos / 2; i++) {
            Thread.Sleep(2000);
            if (EstaCorreindo()) return true;
        }
        return false;
    }

    static void AbrirVentana() {
        string pf86 = Environment.GetFolderPath(Environment.SpecialFolder.ProgramFilesX86);
        string pf64 = Environment.GetFolderPath(Environment.SpecialFolder.ProgramFiles);

        string[] edgePaths = {
            Path.Combine(pf86, "Microsoft", "Edge", "Application", "msedge.exe"),
            Path.Combine(pf64, "Microsoft", "Edge", "Application", "msedge.exe")
        };
        string[] chromePaths = {
            Path.Combine(pf64, "Google", "Chrome", "Application", "chrome.exe"),
            Path.Combine(pf86, "Google", "Chrome", "Application", "chrome.exe")
        };

        string browser = null;
        bool isEdge = false;
        foreach (string p in edgePaths)    { if (File.Exists(p)) { browser = p; isEdge = true; break; } }
        if (browser == null)
            foreach (string p in chromePaths) { if (File.Exists(p)) { browser = p; break; } }

        // Carpeta de perfil dedicada para que aparezca como app independiente en la barra de tareas
        string profileDir = Path.Combine(AppDir, "edge-profile");
        Directory.CreateDirectory(profileDir);

        ProcessStartInfo psi = new ProcessStartInfo();
        psi.UseShellExecute = false;

        if (browser != null) {
            psi.FileName  = browser;
            psi.Arguments = "--app=" + Url +
                            " --user-data-dir=\"" + profileDir + "\"" +
                            " --window-size=1280,800 --window-position=80,40" +
                            " --no-first-run --disable-extensions" +
                            " --disable-sync --no-sync" +
                            " --disable-background-mode" +
                            " --disable-features=msEdgeEnableNurturing,msImplicitSignin";
        } else {
            psi.FileName        = Url;
            psi.UseShellExecute = true;
        }
        Process.Start(psi);
    }

    static string LeerUltimasLineas(string path, int n) {
        try {
            string[] lines = File.ReadAllLines(path);
            int start = Math.Max(0, lines.Length - n);
            return string.Join("\n", lines, start, lines.Length - start);
        } catch { return ""; }
    }
}
