#!/system/bin/sh
# Episode 18: catch one Binder call in the act.
# Run on the Pi as root:  su 0 sh /data/local/tmp/binder_catch_call.sh

T=/sys/kernel/tracing
OUT=/data/local/tmp/binder_call.txt

echo 0 > $T/tracing_on
echo 8192 > $T/buffer_size_kb
echo 1 > $T/events/binder/binder_transaction/enable
echo > $T/trace
echo 1 > $T/tracing_on
service call activity 1598968902 > /dev/null
echo 0 > $T/tracing_on

cp $T/trace $OUT
echo 0 > $T/events/binder/binder_transaction/enable
echo 1408 > $T/buffer_size_kb

# 0x5f4e5446 is 1598968902 written in hexadecimal.
echo "The request, and the line that answers it:"
awk '
    / code=0x5f4e5446$/ && / reply=0 / {
        print; split($0, a, "-"); sub(/ .*/, "", a[2]); caller = a[2]; next
    }
    caller != "" && / reply=1 / && index($0, "dest_thread=" caller " ") { print; exit }
' $OUT
