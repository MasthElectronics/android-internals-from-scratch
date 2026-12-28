#!/system/bin/sh
# Episode 18: catch the InputChannel socket crossing Binder.
# Run on the Pi as root:  su 0 sh /data/local/tmp/binder_fd_trace.sh
# It restarts the InputDemo app and records the kernel's Binder trace points.

T=/sys/kernel/tracing
PKG=com.series.inputdemo
OUT=/data/local/tmp/binder_trace.txt
EVENTS="binder_transaction binder_transaction_received binder_transaction_fd_send binder_transaction_fd_recv"

echo 0 > $T/tracing_on
echo 8192 > $T/buffer_size_kb
for e in $EVENTS; do echo 1 > $T/events/binder/$e/enable; done

am force-stop $PKG
sleep 2
echo > $T/trace
echo 1 > $T/tracing_on
am start -n $PKG/.MainActivity > /dev/null
sleep 3
echo 0 > $T/tracing_on

cp $T/trace $OUT
chmod 644 $OUT
for e in $EVENTS; do echo 0 > $T/events/binder/$e/enable; done
echo 1408 > $T/buffer_size_kb

APP=$(pidof $PKG)
SS=$(pidof system_server)

echo "app=$APP  system_server=$SS"
echo "Binder transactions on the whole device: $(grep -c 'binder_transaction: ' $OUT)"
echo
echo "The addToDisplayAsUser call (code=0x2) and the file descriptor in its reply:"

# Follow the app's main thread: its request, the reply to it, then the fd events.
awk -v app="$APP" -v ss="$SS" '
    index($0, "-" app " ") && / binder_transaction: / && index($0, "dest_proc=" ss " ") && / reply=0 / && / code=0x2$/ {
        req = $0; rep = ""; snd = ""; id = ""; next
    }
    req != "" && rep == "" && / reply=1 / && index($0, "dest_thread=" app " ") {
        rep = $0
        match($0, /transaction=[0-9]+/)
        id = substr($0, RSTART + 12, RLENGTH - 12)
        next
    }
    id != "" && index($0, "binder_transaction_fd_send: transaction=" id " ") { snd = $0; next }
    id != "" && index($0, "binder_transaction_fd_recv: transaction=" id " ") {
        print req; print rep; print snd; print $0; found = 1; exit
    }
    id != "" && index($0, "-" app " ") && / binder_transaction_received: / { req = ""; rep = ""; id = "" }
    END { if (!found) print "Not found. Run the script again." }
' $OUT
