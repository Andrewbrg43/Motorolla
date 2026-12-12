
* Counts up from 0 to MAXV, then down to 0, repeating
* Digits 0-1 show UP or dn, digits 4-5 show the count.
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
CNT     EQU     $0200
DIR     EQU     $0201
MAXV    EQU     $20

        ORG     $0100
START   JSR     CLRDISP
        CLR     CNT
        CLR     DIR
LOOP    JSR     SHOW
        LDX     #$4E20
        JSR     DELAY
        LDAA    KEYFLG
        BEQ     GO
        CLR     KEYFLG
        RTS
GO      TST     DIR
        BNE     DOWN
        LDAA    CNT
        INCA
        STAA    CNT
        CMPA    #MAXV
        BNE     LOOP
        LDAA    #1
        STAA    DIR
        BRA     LOOP
DOWN    LDAA    CNT
        DECA
        STAA    CNT
        BNE     LOOP
        CLR     DIR
        BRA     LOOP

UP / dn label and the count
SHOW    TST     DIR
        BNE     SHDN
        LDAA    #$3E
        STAA    DIG0
        LDAA    #$73
        STAA    DIG1
        BRA     SHNUM
SHDN    LDAA    #$5E
        STAA    DIG0
        LDAA    #$54
        STAA    DIG1
SHNUM   LDX     #DIG4
        STX     DIGADD
        LDAA    CNT
        JSR     OUTHEX2
        RTS
        END
