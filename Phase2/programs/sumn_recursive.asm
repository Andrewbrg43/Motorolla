
* Type N then N values
* The values are stored in RAM, then a RECURSIVE subroutine adds them
* Each call keeps its value on the stack while the deeper calls run.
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
*variables
COUNTN  EQU     $0200
IDX     EQU     $0201
SUMHI   EQU     $0202
SUMLO   EQU     $0203
VALUE   EQU     $0204
PTR     EQU     $0205
ARRAY   EQU     $0210
        ORG     $0100
START   JSR     CLRDISP
*ask how many values
        LDX     #PROMPTN
        JSR     SHOW6
        JSR     GETKEY
        STAA    COUNTN
        JSR     HEX2SEG
        STAA    DIG5
        LDX     #$4000
        JSR     DELAY
*read the values into ARRAY
        LDX     #ARRAY
        STX     PTR
        CLR     IDX
RDLOOP  LDAA    IDX
        CMPA    COUNTN
        BEQ     RDDONE
        JSR     CLRDISP
        LDAA    IDX
        INCA
        JSR     OUTHEX
        LDAA    #$40
        JSR     OUTCH
        JSR     GETBYTE
        LDX     PTR
        STAA    0,X
        INX
        STX     PTR
        INC     IDX
        BRA     RDLOOP
RDDONE  EQU     *
*recursive sum
        LDX     #ARRAY
        LDAB    COUNTN
        JSR     RSUM
        BRA     SHOWRES
*show the result
SHOWRES JSR     CLRDISP
        LDAA    #$6D
        JSR     OUTCH
        LDAA    #$40
        JSR     OUTCH
        LDAA    SUMHI
        JSR     OUTHEX2
        LDAA    SUMLO
        JSR     OUTHEX2
        JSR     GETKEY
        RTS

*in X = address of the list, B = how many values left
RSUM    TSTB
        BNE     RS1
        CLR     SUMHI
        CLR     SUMLO
        RTS
RS1     LDAA    0,X
        PSHA
        INX
        DECB
        BSR     RSUM
        PULA
        ADDA    SUMLO
        STAA    SUMLO
        BCC     RS2
        INC     SUMHI
RS2     RTS

*read two hex digits from the keypad
GETBYTE CLR     VALUE
        JSR     SHOWVAL
        JSR     GETKEY
        STAA    VALUE
        JSR     SHOWVAL
        JSR     GETKEY
        LDAB    VALUE
        ASLB
        ASLB
        ASLB
        ASLB
        ABA
        STAA    VALUE
        JSR     SHOWVAL
        LDX     #$4000
        JSR     DELAY
        LDAA    VALUE
        RTS

*show VALUE on digits 4 and 5
SHOWVAL LDX     #DIG4
        STX     DIGADD
        LDAA    VALUE
        JSR     OUTHEX2
        RTS

PROMPTN FCB     $54,$40,$00,$00,$00,$00
        END
