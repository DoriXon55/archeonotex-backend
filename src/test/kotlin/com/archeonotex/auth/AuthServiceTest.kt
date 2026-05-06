package com.archeonotex.auth

import com.archeonotex.auth.services.AuthServiceImpl
import com.archeonotex.auth.services.GoogleAuthService
import com.archeonotex.auth.services.JwtService
import com.archeonotex.auth.services.RefreshTokenService
import com.archeonotex.user.repositories.UserRepository
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.security.crypto.password.PasswordEncoder



@ExtendWith(MockKExtension::class)
class AuthServiceTest {
    @MockK
    private lateinit var userRepository: UserRepository;

    @MockK
    private lateinit var passwordEncoder: PasswordEncoder

    @MockK
    private lateinit var googleAuthService: GoogleAuthService;

    @MockK
    private lateinit var jwtService: JwtService;

    @MockK
    private lateinit var refreshTokenService: RefreshTokenService;


    @InjectMockKs
    private lateinit var authService: AuthServiceImpl;


    private val googleClientId: String = "test-client_id";

    @Test
    fun `should create user when login via google for the first time`() {

    }

    @Test
    fun `should return existing user when login via google`(){

    }

    @Test
    fun `should login successfully via local auth`(){

    }

    @Test
    fun `should logout user successfully`(){

    }

    @Test
    fun `should throw exception when registering with existing email`() { }

    @Test
    fun `should throw exception when login with incorrect password`() { }

    @Test
    fun `should throw exception when user not found during local login`() { }

    @Test
    fun `should throw exception when trying to use local login for Google account`() {

    }

    @Test
    fun `should throw exception when trying to logout non existing user`() { }

    @Test
    fun `should rotate refresh token successfully`() {
    }


}