
* Whatever is typed on the ASCII keyboard is printed
* Type ESC to return to the monitor
* monitor API
CLRDISP EQU     $F000
NXTDIG  EQU     $F003
OUTHEX  EQU     $F006
OUTHEX2 EQU     $F009
HEX2SEG EQU     $F00C
GETKEY  EQU     $F00F
GETCHAR EQU     $F012
PUTCHAR EQU     $F015
DELAY   EQU     $F018
SHOW6   EQU     $F01B
REDIS   EQU     $FCBC
OUTCH   EQU     $FE3A
DIGADD  EQU     $00F0
KEYFLG  EQU     $00E0
USRIRQ  EQU     $00E4
*display digit addresses
DIG0    EQU     $C110
DIG1    EQU     $C111
DIG2    EQU     $C112
DIG3    EQU     $C113
DIG4    EQU     $C114
DIG5    EQU     $C115

ESC     EQU     $1B

        ORG     $0100
START   LDAA    #$0C
        JSR     PUTCHAR
LOOP    JSR     GETCHAR
        CMPA    #ESC
        BEQ     DONE
        JSR     PUTCHAR
        BRA     LOOP
DONE    RTS
        END
