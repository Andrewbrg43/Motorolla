
* The decimal point after the hours and the minutes is the separator.
* One second is two DELAY calls of 50000 counts
* Press any keypad key to stop and return to the monitor.
*monitor API
CLRDISP EQU     $F000           blank the display, DIGADD = first digit
NXTDIG  EQU     $F003           DIGADD = DIGADD + 1
OUTHEX  EQU     $F006           show low nibble of A as one hex digit, advance
OUTHEX2 EQU     $F009           show A as two hex digits, advance
HEX2SEG EQU     $F00C           A (0-F) -> segment pattern in A
GETKEY  EQU     $F00F           wait for a keypad key, A = key (0-F)
GETCHAR EQU     $F012           wait for a keyboard character, A = ASCII
PUTCHAR EQU     $F015           send A to the terminal
DELAY   EQU     $F018           X = count, wastes time (2 instructions per count)
SHOW6   EQU     $F01B           X -> 6 segment patterns, shown on the 6 digits
REDIS   EQU     $FCBC           DIGADD = first digit (same address as ET-3400)
OUTCH   EQU     $FE3A           show raw pattern A at DIGADD, advance (ET-3400)
DIGADD  EQU     $00F0           2 bytes: address of the current digit
KEYFLG  EQU     $00E0           $FF when a keypad key is waiting (set by the monitor)
USRIRQ  EQU     $00E4           2 bytes: address of a user interrupt routine
*display digit addresses
DIG0    EQU     $C110
DIG1    EQU     $C111
DIG2    EQU     $C112
DIG3    EQU     $C113
DIG4    EQU     $C114
DIG5    EQU     $C115
*variables
HOURS   EQU     $0200
MINS    EQU     $0201
SECS    EQU     $0202

        ORG     $0100
START   JSR     CLRDISP
        CLR     HOURS
        CLR     MINS
        CLR     SECS
LOOP    JSR     SHOWTIME
        LDX     #$C350
        JSR     DELAY
        LDX     #$C350
        JSR     DELAY
        LDAA    KEYFLG
        BEQ     GO
        CLR     KEYFLG
        RTS
GO      JSR     TICK
        BRA     LOOP

*add one second, overflows reset to 0
TICK    LDAA    SECS
        ADDA    #1
        DAA
        STAA    SECS
        CMPA    #$60
        BNE     TDONE
        CLR     SECS
        LDAA    MINS
        ADDA    #1
        DAA
        STAA    MINS
        CMPA    #$60
        BNE     TDONE
        CLR     MINS
        LDAA    HOURS
        ADDA    #1
        DAA
        STAA    HOURS
        CMPA    #$24
        BNE     TDONE
        CLR     HOURS
TDONE   RTS

*HH.MM.SS on the six digits
SHOWTIME JSR    REDIS
        LDAA    HOURS
        JSR     SHOWDP
        LDAA    MINS
        JSR     SHOWDP
        LDAA    SECS
        JSR     OUTHEX2
        RTS

*show A as two digits with the decimal point on the second
SHOWDP  PSHA
        LSRA
        LSRA
        LSRA
        LSRA
        JSR     HEX2SEG
        JSR     OUTCH
        PULA
        JSR     HEX2SEG
        ORAA    #$80
        JSR     OUTCH
        RTS
        END
